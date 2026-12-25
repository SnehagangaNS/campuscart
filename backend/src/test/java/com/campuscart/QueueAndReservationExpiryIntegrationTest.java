package com.campuscart;

import com.campuscart.dto.CreatePurchaseRequest;
import com.campuscart.dto.PurchaseRequestActionNote;
import com.campuscart.dto.PurchaseRequestDto;
import com.campuscart.dto.TransactionDto;
import com.campuscart.entity.*;
import com.campuscart.exception.ConflictException;
import com.campuscart.repository.*;
import com.campuscart.service.PurchaseRequestService;
import com.campuscart.service.ReservationExpiryService;
import com.campuscart.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class QueueAndReservationExpiryIntegrationTest {

    @Autowired private CategoryRepository categoryRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private PurchaseRequestRepository purchaseRequestRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private MeetupRepository meetupRepository;
    @Autowired private ConversationRepository conversationRepository;
    @Autowired private MessageRepository messageRepository;
    @Autowired private ReportRepository reportRepository;
    @Autowired private WishlistRepository wishlistRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PurchaseRequestService purchaseRequestService;
    @Autowired private ReservationExpiryService expiryService;
    @Autowired private TransactionService transactionService;

    private Student seller;
    private Student buyerA;
    private Student buyerB;
    private Student buyerC;
    private Student buyerD;
    private Product calculator;

    @BeforeEach
    void setUp() {
        reportRepository.deleteAll();
        meetupRepository.deleteAll();
        transactionRepository.deleteAll();
        purchaseRequestRepository.deleteAll();
        messageRepository.deleteAll();
        conversationRepository.deleteAll();
        wishlistRepository.deleteAll();
        productRepository.deleteAll();
        studentRepository.deleteAll();
        categoryRepository.deleteAll();

        Category cat = new Category();
        cat.setName("Electronics");
        cat.setSlug("electronics");
        cat.setDescription("Calculators and gadgets");
        cat.setIconName("Laptop");
        cat.setDisplayOrder(1);
        cat = categoryRepository.save(cat);

        seller = createStudent("Seller", "seller@q.edu", "1CC23Q0001");
        buyerA = createStudent("Buyer A", "a@q.edu", "1CC23Q0002");
        buyerB = createStudent("Buyer B", "b@q.edu", "1CC23Q0003");
        buyerC = createStudent("Buyer C", "c@q.edu", "1CC23Q0004");
        buyerD = createStudent("Buyer D", "d@q.edu", "1CC23Q0005");

        calculator = new Product();
        calculator.setTitle("Casio fx-991EX Calculator");
        calculator.setDescription("Scientific calculator in excellent condition.");
        calculator.setPrice(new BigDecimal("450.00"));
        calculator.setCondition(ProductCondition.LIKE_NEW);
        calculator.setStatus(ProductStatus.AVAILABLE);
        calculator.setSeller(seller);
        calculator.setCategory(cat);
        calculator = productRepository.save(calculator);
    }

    @Test
    void testCase1_multipleRequestsMaintainedInFcfsOrderAndSkipBlocked() {
        PurchaseRequestDto reqA = submitRequest(buyerA);
        PurchaseRequestDto reqB = submitRequest(buyerB);
        PurchaseRequestDto reqC = submitRequest(buyerC);

        // Set identical timestamps on A and B to verify secondary ID tie-breaking
        LocalDateTime sameTime = LocalDateTime.of(2026, 12, 25, 10, 0);
        setCreatedAt(reqA.getId(), sameTime);
        setCreatedAt(reqB.getId(), sameTime);
        setCreatedAt(reqC.getId(), sameTime.plusMinutes(10));

        List<PurchaseRequestDto> incoming = purchaseRequestService.getIncomingSellerRequests(seller.getId());
        assertEquals(3, incoming.size());
        assertEquals(reqA.getId(), incoming.get(0).getId());
        assertEquals(1, incoming.get(0).getQueuePosition());
        assertEquals(3, incoming.get(0).getQueueLength());

        assertEquals(reqB.getId(), incoming.get(1).getId());
        assertEquals(2, incoming.get(1).getQueuePosition());

        assertEquals(reqC.getId(), incoming.get(2).getId());
        assertEquals(3, incoming.get(2).getQueuePosition());

        // Seller cannot skip Buyer A to accept Buyer B first
        assertThrows(ConflictException.class, () ->
                purchaseRequestService.acceptPurchaseRequest(seller.getId(), reqB.getId(), null));
    }

    @Test
    void testCase2_cancelAcceptedReservationPromotesNextBuyerAndKeepsOthersWaiting() {
        PurchaseRequestDto reqA = submitRequest(buyerA);
        PurchaseRequestDto reqB = submitRequest(buyerB);
        PurchaseRequestDto reqC = submitRequest(buyerC);

        PurchaseRequestDto acceptedA = purchaseRequestService.acceptPurchaseRequest(
                seller.getId(), reqA.getId(), actionNote("Accepted A"));
        assertEquals(PurchaseRequestStatus.ACCEPTED, acceptedA.getStatus());
        assertNotNull(acceptedA.getAcceptedAt());
        assertNotNull(acceptedA.getExpiresAt());
        assertEquals(48, Duration.between(acceptedA.getAcceptedAt(), acceptedA.getExpiresAt()).toHours());

        // Waiting buyers stay REQUESTED (not rejected!)
        assertEquals(PurchaseRequestStatus.REQUESTED, purchaseRequestRepository.findById(reqB.getId()).orElseThrow().getStatus());
        assertEquals(PurchaseRequestStatus.REQUESTED, purchaseRequestRepository.findById(reqC.getId()).orElseThrow().getStatus());

        // New buyer D CAN join the waiting queue while active reservation exists (behind B and C)
        PurchaseRequestDto reqD = submitRequest(buyerD);
        assertEquals(PurchaseRequestStatus.REQUESTED, reqD.getStatus());
        assertEquals("WAITING", reqD.getReservationStatus());
        assertEquals(3, reqD.getQueuePosition());
        assertEquals(3, reqD.getQueueLength());

        // Currently reserved buyer A and waiting buyer B cannot submit duplicate active requests
        assertThrows(ConflictException.class, () -> submitRequest(buyerA));
        assertThrows(ConflictException.class, () -> submitRequest(buyerB));

        // Buyer A cancels -> Buyer B automatically promoted, Buyer C stays waiting at #1, Buyer D at #2
        PurchaseRequestDto cancelledA = purchaseRequestService.cancelPurchaseRequest(
                buyerA.getId(), reqA.getId(), actionNote("Changed mind"));
        assertEquals(PurchaseRequestStatus.CANCELLED, cancelledA.getStatus());

        Transaction txA = transactionRepository.findByPurchaseRequestId(reqA.getId()).orElseThrow();
        assertEquals(TransactionStatus.CANCELLED, txA.getStatus());

        PurchaseRequest promotedB = purchaseRequestRepository.findById(reqB.getId()).orElseThrow();
        assertEquals(PurchaseRequestStatus.ACCEPTED, promotedB.getStatus());
        assertTrue(promotedB.isPromotedFromQueue());
        assertNotNull(promotedB.getAcceptedAt());
        assertNotNull(promotedB.getExpiresAt());

        assertTrue(transactionRepository.findByPurchaseRequestId(reqB.getId()).isPresent());
        assertEquals(ProductStatus.RESERVED, productRepository.findById(calculator.getId()).orElseThrow().getStatus());

        // Buyer C remains in waiting queue at position #1 of 2 (D is #2)
        List<PurchaseRequestDto> sentC = purchaseRequestService.getMySentRequests(buyerC.getId());
        assertEquals(1, sentC.get(0).getQueuePosition());
        assertEquals(2, sentC.get(0).getQueueLength());

        // Persistent chat notifications were sent
        List<Message> allMessages = messageRepository.findAll();
        assertTrue(allMessages.size() >= 3, "Expected accepted, cancelled, and promotion notifications");
        assertTrue(allMessages.stream().anyMatch(m -> m.getContent().contains("promoted")));
        assertTrue(allMessages.stream().anyMatch(m -> m.getContent().contains("cancelled")));
    }

    @Test
    void testCase3And4_reservationExpiryWorksInBackendAndPromotesNextOrReleasesProduct() {
        PurchaseRequestDto reqA = submitRequest(buyerA);
        PurchaseRequestDto reqB = submitRequest(buyerB);

        purchaseRequestService.acceptPurchaseRequest(seller.getId(), reqA.getId(), null);

        // Pre-expiry warning triggers once when inside warning window
        PurchaseRequest prA = purchaseRequestRepository.findById(reqA.getId()).orElseThrow();
        prA.setExpiresAt(Instant.now().plus(Duration.ofHours(2)));
        purchaseRequestRepository.save(prA);

        assertEquals(1, expiryService.sendExpiryWarnings());
        assertEquals(0, expiryService.sendExpiryWarnings(), "Warning must not be sent twice");

        // Move Buyer A's expiry into the past (simulating 48h elapsed while app closed)
        prA = purchaseRequestRepository.findById(reqA.getId()).orElseThrow();
        prA.setExpiresAt(Instant.now().minus(Duration.ofMinutes(5)));
        purchaseRequestRepository.save(prA);

        int expired = expiryService.processExpiredReservations();
        assertEquals(1, expired);

        PurchaseRequest expiredA = purchaseRequestRepository.findById(reqA.getId()).orElseThrow();
        assertEquals(PurchaseRequestStatus.EXPIRED, expiredA.getStatus());
        assertEquals(TransactionStatus.EXPIRED,
                transactionRepository.findByPurchaseRequestId(reqA.getId()).orElseThrow().getStatus());

        PurchaseRequest promotedB = purchaseRequestRepository.findById(reqB.getId()).orElseThrow();
        assertEquals(PurchaseRequestStatus.ACCEPTED, promotedB.getStatus());
        assertTrue(promotedB.isPromotedFromQueue());

        // Now expire Buyer B when NO waiting buyers remain -> product returns to AVAILABLE
        promotedB.setExpiresAt(Instant.now().minus(Duration.ofMinutes(1)));
        purchaseRequestRepository.save(promotedB);

        assertEquals(1, expiryService.processExpiredReservations());
        assertEquals(PurchaseRequestStatus.EXPIRED, purchaseRequestRepository.findById(reqB.getId()).orElseThrow().getStatus());
        assertEquals(ProductStatus.AVAILABLE, productRepository.findById(calculator.getId()).orElseThrow().getStatus());
    }

    @Test
    void testCase5_handoverSafetyClosesQueueAndBlocksExpiredConfirmation() {
        PurchaseRequestDto reqA = submitRequest(buyerA);
        PurchaseRequestDto reqB = submitRequest(buyerB);
        PurchaseRequestDto reqC = submitRequest(buyerC);

        PurchaseRequestDto accepted = purchaseRequestService.acceptPurchaseRequest(seller.getId(), reqA.getId(), null);
        Long txId = accepted.getTransaction().getId();

        // Only buyer confirms -> still RESERVED / PENDING_CONFIRMATION
        TransactionDto afterBuyer = transactionService.confirmTransaction(buyerA.getId(), txId);
        assertEquals(TransactionStatus.PENDING_CONFIRMATION, afterBuyer.getStatus());
        assertEquals(ProductStatus.RESERVED, productRepository.findById(calculator.getId()).orElseThrow().getStatus());

        // Seller confirms -> COMPLETED / SOLD and waiting requests CLOSED (not deleted!)
        TransactionDto afterSeller = transactionService.confirmTransaction(seller.getId(), txId);
        assertEquals(TransactionStatus.COMPLETED, afterSeller.getStatus());
        assertEquals(ProductStatus.SOLD, productRepository.findById(calculator.getId()).orElseThrow().getStatus());
        assertEquals(PurchaseRequestStatus.COMPLETED, purchaseRequestRepository.findById(reqA.getId()).orElseThrow().getStatus());
        assertEquals(PurchaseRequestStatus.CLOSED, purchaseRequestRepository.findById(reqB.getId()).orElseThrow().getStatus());
        assertEquals(PurchaseRequestStatus.CLOSED, purchaseRequestRepository.findById(reqC.getId()).orElseThrow().getStatus());

        // Completed transaction cannot be cancelled
        assertThrows(ConflictException.class, () ->
                purchaseRequestService.cancelPurchaseRequest(buyerA.getId(), reqA.getId(), null));

        // New buyer cannot request sold product
        assertThrows(ConflictException.class, () -> submitRequest(buyerD));
    }

    @Test
    void testCase5b_confirmingOverdueReservationCommitsExpiryAndRejectsCompletion() {
        PurchaseRequestDto reqA = submitRequest(buyerA);
        PurchaseRequestDto reqB = submitRequest(buyerB);

        PurchaseRequestDto accepted = purchaseRequestService.acceptPurchaseRequest(seller.getId(), reqA.getId(), null);
        Long txId = accepted.getTransaction().getId();

        PurchaseRequest prA = purchaseRequestRepository.findById(reqA.getId()).orElseThrow();
        prA.setExpiresAt(Instant.now().minus(Duration.ofSeconds(10)));
        purchaseRequestRepository.save(prA);

        // Attempted confirmation must fail with 409 AND commit expiry + promotion of Buyer B
        assertThrows(ConflictException.class, () -> transactionService.confirmTransaction(buyerA.getId(), txId));

        assertEquals(PurchaseRequestStatus.EXPIRED, purchaseRequestRepository.findById(reqA.getId()).orElseThrow().getStatus());
        assertEquals(PurchaseRequestStatus.ACCEPTED, purchaseRequestRepository.findById(reqB.getId()).orElseThrow().getStatus());
        assertEquals(ProductStatus.RESERVED, productRepository.findById(calculator.getId()).orElseThrow().getStatus());
    }

    @Test
    void testCase6_duplicateActiveRequestsPrevented() {
        submitRequest(buyerA);
        assertThrows(ConflictException.class, () -> submitRequest(buyerA));
    }

    @Test
    void testCase7_concurrentCancelAndExpiryCreateExactlyOnePromotion() throws Exception {
        PurchaseRequestDto reqA = submitRequest(buyerA);
        PurchaseRequestDto reqB = submitRequest(buyerB);
        PurchaseRequestDto reqC = submitRequest(buyerC);

        purchaseRequestService.acceptPurchaseRequest(seller.getId(), reqA.getId(), null);
        PurchaseRequest prA = purchaseRequestRepository.findById(reqA.getId()).orElseThrow();
        prA.setExpiresAt(Instant.now().minus(Duration.ofSeconds(5)));
        purchaseRequestRepository.save(prA);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(1);

        Future<?> cancelFuture = pool.submit(() -> {
            try {
                latch.await(5, TimeUnit.SECONDS);
                purchaseRequestService.cancelPurchaseRequest(buyerA.getId(), reqA.getId(), null);
            } catch (Exception ignored) {
                // Expected if expiry committed first
            }
        });

        Future<?> expiryFuture = pool.submit(() -> {
            try {
                latch.await(5, TimeUnit.SECONDS);
                expiryService.processExpiredReservations();
            } catch (Exception ignored) {
                // Expected if cancel committed first
            }
        });

        latch.countDown();
        cancelFuture.get(10, TimeUnit.SECONDS);
        expiryFuture.get(10, TimeUnit.SECONDS);
        pool.shutdown();

        long acceptedCount = purchaseRequestRepository.findAll().stream()
                .filter(p -> p.getProduct().getId().equals(calculator.getId()))
                .filter(p -> p.getStatus() == PurchaseRequestStatus.ACCEPTED)
                .count();
        assertEquals(1, acceptedCount, "Exactly one buyer must hold the active reservation");
        assertEquals(PurchaseRequestStatus.ACCEPTED, purchaseRequestRepository.findById(reqB.getId()).orElseThrow().getStatus());
        assertEquals(PurchaseRequestStatus.REQUESTED, purchaseRequestRepository.findById(reqC.getId()).orElseThrow().getStatus());
    }

    @Test
    void exactUserScenario_bhavanaPoorvikaHarshiniBook500() {
        Student bhavana = createStudent("Bhavana", "bhavana@s.edu", "1CC23S0001");
        Student poorvika = createStudent("Poorvika", "poorvika@s.edu", "1CC23S0002");
        Student harshini = createStudent("Harshini", "harshini@s.edu", "1CC23S0003");

        Product book = new Product();
        book.setTitle("BOOK");
        book.setDescription("Engineering textbook");
        book.setPrice(new BigDecimal("500.00"));
        book.setCondition(ProductCondition.GOOD);
        book.setStatus(ProductStatus.AVAILABLE);
        book.setSeller(bhavana);
        book.setCategory(calculator.getCategory());
        book = productRepository.save(book);

        // 1-2. Poorvika and Harshini request BOOK - ₹500
        CreatePurchaseRequest pReq = new CreatePurchaseRequest();
        pReq.setProductId(book.getId());
        PurchaseRequestDto poorvikaPr = purchaseRequestService.createPurchaseRequest(poorvika.getId(), pReq);

        CreatePurchaseRequest hReq = new CreatePurchaseRequest();
        hReq.setProductId(book.getId());
        PurchaseRequestDto harshiniPr = purchaseRequestService.createPurchaseRequest(harshini.getId(), hReq);

        // 3-4. Both stored in chronological order
        List<PurchaseRequestDto> queueBefore = purchaseRequestService.getIncomingSellerRequests(bhavana.getId());
        assertEquals(2, queueBefore.size());
        assertEquals(poorvikaPr.getId(), queueBefore.get(0).getId());
        assertEquals(1, queueBefore.get(0).getQueuePosition());
        assertEquals(harshiniPr.getId(), queueBefore.get(1).getId());
        assertEquals(2, queueBefore.get(1).getQueuePosition());

        // 5-7. Bhavana accepts Poorvika -> Harshini stays WAITING (NOT REJECTED), 48h countdown set
        PurchaseRequestDto acceptedPoorvika = purchaseRequestService.acceptPurchaseRequest(
                bhavana.getId(), poorvikaPr.getId(), actionNote("Accepted Poorvika"));
        assertEquals(PurchaseRequestStatus.ACCEPTED, acceptedPoorvika.getStatus());
        assertEquals("ACTIVE", acceptedPoorvika.getReservationStatus());
        assertEquals(48, Duration.between(acceptedPoorvika.getAcceptedAt(), acceptedPoorvika.getExpiresAt()).toHours());

        List<PurchaseRequestDto> queueAfterAccept = purchaseRequestService.getIncomingSellerRequests(bhavana.getId());
        PurchaseRequestDto harshiniAfter = queueAfterAccept.stream()
                .filter(r -> r.getId().equals(harshiniPr.getId())).findFirst().orElseThrow();
        assertEquals(PurchaseRequestStatus.REQUESTED, harshiniAfter.getStatus());
        assertEquals("WAITING", harshiniAfter.getReservationStatus());
        assertEquals(1, harshiniAfter.getQueuePosition());
        assertNotEquals(PurchaseRequestStatus.REJECTED, harshiniAfter.getStatus());

        // 8-10. Cancel Poorvika -> Harshini auto-promoted with fresh 48-hour window
        purchaseRequestService.cancelPurchaseRequest(poorvika.getId(), poorvikaPr.getId(), actionNote("Cancelling"));
        PurchaseRequest promotedHarshini = purchaseRequestRepository.findById(harshiniPr.getId()).orElseThrow();
        assertEquals(PurchaseRequestStatus.ACCEPTED, promotedHarshini.getStatus());
        assertTrue(promotedHarshini.isPromotedFromQueue());
        assertEquals(48, Duration.between(promotedHarshini.getAcceptedAt(), promotedHarshini.getExpiresAt()).toHours());

        // 11-12. Simulate Harshini's 48h expiry -> EXPIRED & product released to AVAILABLE
        promotedHarshini.setExpiresAt(Instant.now().minus(Duration.ofSeconds(1)));
        purchaseRequestRepository.save(promotedHarshini);
        assertEquals(1, expiryService.processExpiredReservations());
        assertEquals(PurchaseRequestStatus.EXPIRED, purchaseRequestRepository.findById(harshiniPr.getId()).orElseThrow().getStatus());
        assertEquals(ProductStatus.AVAILABLE, productRepository.findById(book.getId()).orElseThrow().getStatus());
    }

    @Test
    void exactUserScenario_joinQueueWhileReserved_cancelAndExpiry() {
        Student bhavana = createStudent("Bhavana", "bhavana2@s.edu", "1CC23S0101");
        Student poorvika = createStudent("Poorvika", "poorvika2@s.edu", "1CC23S0102");
        Student harshini = createStudent("Harshini", "harshini2@s.edu", "1CC23S0103");
        Student buyerC = createStudent("Buyer C", "buyerc2@s.edu", "1CC23S0104");

        // --- Sub-scenario A: Cancel promotes Harshini joined AFTER reservation ---
        Product book1 = new Product();
        book1.setTitle("BOOK");
        book1.setDescription("Reserved queue test book (cancel)");
        book1.setPrice(new BigDecimal("500.00"));
        book1.setCondition(ProductCondition.GOOD);
        book1.setStatus(ProductStatus.AVAILABLE);
        book1.setSeller(bhavana);
        book1.setCategory(calculator.getCategory());
        book1 = productRepository.save(book1);

        CreatePurchaseRequest rP1 = new CreatePurchaseRequest();
        rP1.setProductId(book1.getId());
        PurchaseRequestDto poorvika1 = purchaseRequestService.createPurchaseRequest(poorvika.getId(), rP1);
        purchaseRequestService.acceptPurchaseRequest(bhavana.getId(), poorvika1.getId(), actionNote("Accepted Poorvika"));
        assertEquals(ProductStatus.RESERVED, productRepository.findById(book1.getId()).orElseThrow().getStatus());

        // Harshini & Buyer C join queue while BOOK is RESERVED
        CreatePurchaseRequest rH1 = new CreatePurchaseRequest();
        rH1.setProductId(book1.getId());
        PurchaseRequestDto harshini1 = purchaseRequestService.createPurchaseRequest(harshini.getId(), rH1);
        assertEquals(PurchaseRequestStatus.REQUESTED, harshini1.getStatus());
        assertEquals("WAITING", harshini1.getReservationStatus());
        assertEquals(1, harshini1.getQueuePosition());

        CreatePurchaseRequest rC1 = new CreatePurchaseRequest();
        rC1.setProductId(book1.getId());
        PurchaseRequestDto c1 = purchaseRequestService.createPurchaseRequest(buyerC.getId(), rC1);
        assertEquals(2, c1.getQueuePosition());
        assertEquals(2, c1.getQueueLength());

        // Seller cannot request own reserved item; Poorvika & Harshini cannot duplicate
        CreatePurchaseRequest rSelf = new CreatePurchaseRequest();
        rSelf.setProductId(book1.getId());
        assertThrows(com.campuscart.exception.BadRequestException.class,
                () -> purchaseRequestService.createPurchaseRequest(bhavana.getId(), rSelf));
        assertThrows(ConflictException.class,
                () -> purchaseRequestService.createPurchaseRequest(poorvika.getId(), rP1));
        assertThrows(ConflictException.class,
                () -> purchaseRequestService.createPurchaseRequest(harshini.getId(), rH1));

        // Poorvika cancels -> Harshini auto-promoted with fresh 48h timer; Buyer C stays waiting #1
        purchaseRequestService.cancelPurchaseRequest(poorvika.getId(), poorvika1.getId(), actionNote("Cancel"));
        PurchaseRequest promotedH1 = purchaseRequestRepository.findById(harshini1.getId()).orElseThrow();
        assertEquals(PurchaseRequestStatus.ACCEPTED, promotedH1.getStatus());
        assertTrue(promotedH1.isPromotedFromQueue());
        assertEquals(48, Duration.between(promotedH1.getAcceptedAt(), promotedH1.getExpiresAt()).toHours());
        assertEquals(1, purchaseRequestService.getMySentRequests(buyerC.getId()).get(0).getQueuePosition());

        // --- Sub-scenario B: Expiry promotes Harshini joined AFTER reservation ---
        Product book2 = new Product();
        book2.setTitle("BOOK");
        book2.setDescription("Reserved queue test book (expiry)");
        book2.setPrice(new BigDecimal("500.00"));
        book2.setCondition(ProductCondition.GOOD);
        book2.setStatus(ProductStatus.AVAILABLE);
        book2.setSeller(bhavana);
        book2.setCategory(calculator.getCategory());
        book2 = productRepository.save(book2);

        CreatePurchaseRequest rP2 = new CreatePurchaseRequest();
        rP2.setProductId(book2.getId());
        PurchaseRequestDto poorvika2 = purchaseRequestService.createPurchaseRequest(poorvika.getId(), rP2);
        purchaseRequestService.acceptPurchaseRequest(bhavana.getId(), poorvika2.getId(), null);

        CreatePurchaseRequest rH2 = new CreatePurchaseRequest();
        rH2.setProductId(book2.getId());
        PurchaseRequestDto harshini2 = purchaseRequestService.createPurchaseRequest(harshini.getId(), rH2);
        assertEquals("WAITING", harshini2.getReservationStatus());
        assertEquals(1, harshini2.getQueuePosition());

        PurchaseRequest p2Entity = purchaseRequestRepository.findById(poorvika2.getId()).orElseThrow();
        p2Entity.setExpiresAt(Instant.now().minus(Duration.ofSeconds(10)));
        purchaseRequestRepository.save(p2Entity);

        assertEquals(1, expiryService.processExpiredReservations());
        assertEquals(PurchaseRequestStatus.EXPIRED, purchaseRequestRepository.findById(poorvika2.getId()).orElseThrow().getStatus());
        PurchaseRequest promotedH2 = purchaseRequestRepository.findById(harshini2.getId()).orElseThrow();
        assertEquals(PurchaseRequestStatus.ACCEPTED, promotedH2.getStatus());
        assertTrue(promotedH2.isPromotedFromQueue());
        assertEquals(48, Duration.between(promotedH2.getAcceptedAt(), promotedH2.getExpiresAt()).toHours());
    }

    private PurchaseRequestActionNote actionNote(String text) {
        PurchaseRequestActionNote note = new PurchaseRequestActionNote();
        note.setNote(text);
        return note;
    }

    private PurchaseRequestDto submitRequest(Student buyer) {
        CreatePurchaseRequest req = new CreatePurchaseRequest();
        req.setProductId(calculator.getId());
        req.setBuyerNote("Interested in buying");
        return purchaseRequestService.createPurchaseRequest(buyer.getId(), req);
    }

    private void setCreatedAt(Long requestId, LocalDateTime createdAt) {
        jdbcTemplate.update(
                "UPDATE purchase_requests SET created_at = ? WHERE id = ?",
                createdAt, requestId);
    }

    private Student createStudent(String name, String email, String usn) {
        Student s = new Student();
        s.setFullName(name);
        s.setEmail(email);
        s.setStudentId(usn);
        s.setDepartment("CSE");
        s.setSemester(6);
        s.setPhoneNumber("9876543210");
        s.setPasswordHash(passwordEncoder.encode("Campus@123"));
        s.setRole(Role.STUDENT);
        s.setEnabled(true);
        return studentRepository.save(s);
    }
}
