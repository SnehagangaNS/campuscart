package com.campuscart;

import com.campuscart.dto.*;
import com.campuscart.entity.*;
import com.campuscart.repository.*;
import com.campuscart.service.PurchaseRequestService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusCartIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private PurchaseRequestRepository purchaseRequestRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private MeetupRepository meetupRepository;
    @Autowired private WishlistRepository wishlistRepository;
    @Autowired private ConversationRepository conversationRepository;
    @Autowired private ReportRepository reportRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private PurchaseRequestService purchaseRequestService;

    private Category booksCategory;

    @BeforeEach
    void cleanAndSeedCategory() {
        reportRepository.deleteAll();
        meetupRepository.deleteAll();
        transactionRepository.deleteAll();
        purchaseRequestRepository.deleteAll();
        conversationRepository.deleteAll();
        wishlistRepository.deleteAll();
        productRepository.deleteAll();
        studentRepository.deleteAll();
        categoryRepository.deleteAll();

        Category cat = new Category();
        cat.setName("Books");
        cat.setSlug("books");
        cat.setDescription("Textbooks and guides");
        cat.setIconName("BookOpen");
        cat.setDisplayOrder(1);
        booksCategory = categoryRepository.save(cat);
    }

    private String registerAndGetToken(String name, String email, String usn) throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setFullName(name);
        req.setEmail(email);
        req.setStudentId(usn);
        req.setDepartment("CSE");
        req.setSemester(5);
        req.setPhoneNumber("9876543210");
        req.setPassword("Campus@123");
        req.setConfirmPassword("Campus@123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void endToEndMarketplaceFlowAndAuthorization() throws Exception {
        String sellerToken = registerAndGetToken("Seller One", "seller@campus.edu", "1CC23CS001");
        String buyerToken = registerAndGetToken("Buyer Two", "buyer@campus.edu", "1CC23CS002");
        String outsiderToken = registerAndGetToken("Outsider Three", "outsider@campus.edu", "1CC23CS003");

        // 1. Student cannot access admin endpoint
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isForbidden());

        // 2. Seller creates a product with image upload
        ProductCreateRequest createReq = new ProductCreateRequest();
        createReq.setTitle("Operating Systems Textbook");
        createReq.setDescription("Silberschatz OS textbook in great condition for 5th semester.");
        createReq.setPrice(new BigDecimal("220.00"));
        createReq.setOriginalPrice(new BigDecimal("700.00"));
        createReq.setCondition(ProductCondition.GOOD);
        createReq.setCategoryId(booksCategory.getId());

        MockMultipartFile productPart = new MockMultipartFile(
                "product", "", MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(createReq));
        MockMultipartFile imagePart = new MockMultipartFile(
                "images", "os-book.png", MediaType.IMAGE_PNG_VALUE,
                new byte[]{1, 2, 3, 4, 5});

        MvcResult productRes = mockMvc.perform(multipart("/api/products")
                        .file(productPart)
                        .file(imagePart)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Operating Systems Textbook"))
                .andReturn();

        long productId = objectMapper.readTree(productRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Buyer searches & filters products
        mockMvc.perform(get("/api/products")
                        .param("keyword", "Operating")
                        .param("categoryId", booksCategory.getId().toString())
                        .param("sort", "price_asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(productId));

        // 4. Buyer adds to wishlist, duplicate rejected
        mockMvc.perform(post("/api/wishlist/" + productId)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/wishlist/" + productId)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isConflict());

        // 5. Buyer starts chat, outsider blocked
        CreateConversationRequest chatReq = new CreateConversationRequest();
        chatReq.setProductId(productId);
        chatReq.setInitialMessage("Hi, is this textbook still available?");

        MvcResult convRes = mockMvc.perform(post("/api/conversations")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long convId = objectMapper.readTree(convRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/conversations/" + convId + "/messages")
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());

        // 6. Buyer submits purchase request, seller cannot buy own item
        CreatePurchaseRequest prReq = new CreatePurchaseRequest();
        prReq.setProductId(productId);
        prReq.setBuyerNote("Can pick up near library tomorrow.");

        mockMvc.perform(post("/api/purchase-requests")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prReq)))
                .andExpect(status().isBadRequest());

        MvcResult prRes = mockMvc.perform(post("/api/purchase-requests")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long prId = objectMapper.readTree(prRes.getResponse().getContentAsString()).get("id").asLong();

        // 7. Seller accepts purchase request -> product RESERVED, transaction created
        MvcResult acceptRes = mockMvc.perform(put("/api/purchase-requests/" + prId + "/accept")
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Accepted! Let's meet tomorrow.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.productStatus").value("RESERVED"))
                .andReturn();
        long txId = objectMapper.readTree(acceptRes.getResponse().getContentAsString())
                .get("transaction").get("id").asLong();

        // 8. Meetup proposed and confirmed by both
        MeetupRequest meetupReq = new MeetupRequest();
        meetupReq.setPurchaseRequestId(prId);
        meetupReq.setLocation("Main Library Steps");
        meetupReq.setMeetupDate(LocalDate.now().plusDays(1));
        meetupReq.setMeetupTime(LocalTime.of(16, 30));
        meetupReq.setNotes("Will pay via UPI on spot.");

        MvcResult meetupRes = mockMvc.perform(post("/api/meetups")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(meetupReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long meetupId = objectMapper.readTree(meetupRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/meetups/" + meetupId + "/confirm")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // 9. Buyer and Seller confirm transaction -> Product SOLD
        mockMvc.perform(put("/api/transactions/" + txId + "/confirm")
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_CONFIRMATION"));

        mockMvc.perform(put("/api/transactions/" + txId + "/confirm")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLD"));
    }

    @Test
    void adminCanAccessDashboardAfterAdminLogin() throws Exception {
        Student admin = new Student();
        admin.setFullName("Campus Admin");
        admin.setEmail("admin@campuscart.test");
        admin.setStudentId("ADMIN999");
        admin.setDepartment("Admin");
        admin.setSemester(8);
        admin.setPhoneNumber("9999900001");
        admin.setPasswordHash(passwordEncoder.encode("AdminTest@123"));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        studentRepository.save(admin);

        LoginRequest login = new LoginRequest();
        login.setEmail("admin@campuscart.test");
        login.setPassword("AdminTest@123");

        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        String adminToken = objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRegisteredStudents").exists());
    }

    @Test
    void concurrentAcceptAttemptsAllowOnlyOneWinner() throws Exception {
        Student seller = createDirectStudent("Seller", "s1@campus.edu", "1CC23CS101");
        Student buyer1 = createDirectStudent("Buyer1", "b1@campus.edu", "1CC23CS102");
        Student buyer2 = createDirectStudent("Buyer2", "b2@campus.edu", "1CC23CS103");

        Product product = new Product();
        product.setTitle("Scientific Calculator");
        product.setDescription("Casio fx-991EX in working condition.");
        product.setPrice(new BigDecimal("450.00"));
        product.setCondition(ProductCondition.LIKE_NEW);
        product.setStatus(ProductStatus.AVAILABLE);
        product.setSeller(seller);
        product.setCategory(booksCategory);
        product = productRepository.save(product);

        CreatePurchaseRequest r1 = new CreatePurchaseRequest();
        r1.setProductId(product.getId());
        PurchaseRequestDto pr1 = purchaseRequestService.createPurchaseRequest(buyer1.getId(), r1);

        CreatePurchaseRequest r2 = new CreatePurchaseRequest();
        r2.setProductId(product.getId());
        PurchaseRequestDto pr2 = purchaseRequestService.createPurchaseRequest(buyer2.getId(), r2);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (Long reqId : List.of(pr1.getId(), pr2.getId())) {
            tasks.add(() -> {
                startLatch.await(5, TimeUnit.SECONDS);
                try {
                    purchaseRequestService.acceptPurchaseRequest(seller.getId(), reqId, null);
                    return true;
                } catch (Exception ex) {
                    return false;
                }
            });
        }

        List<Future<Boolean>> futures = new ArrayList<>();
        for (Callable<Boolean> task : tasks) {
            futures.add(pool.submit(task));
        }
        startLatch.countDown();

        int successes = 0;
        for (Future<Boolean> future : futures) {
            if (Boolean.TRUE.equals(future.get(10, TimeUnit.SECONDS))) {
                successes++;
            }
        }
        pool.shutdown();

        assertEquals(1, successes, "Exactly one concurrent accept must succeed");
        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertEquals(ProductStatus.RESERVED, updated.getStatus());
    }

    private Student createDirectStudent(String name, String email, String usn) {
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
