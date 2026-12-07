package com.campuscart.config;

import com.campuscart.entity.*;
import com.campuscart.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final StudentRepository studentRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public DataSeeder(
            StudentRepository studentRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            PurchaseRequestRepository purchaseRequestRepository,
            PasswordEncoder passwordEncoder,
            AppProperties appProperties) {
        this.studentRepository = studentRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional
    public void run(String... args) {
        bootstrapAdminIfEnabled();
        if (studentRepository.countByRole(Role.STUDENT) == 0) {
            seedDemoMarketplace();
        }
    }

    private void bootstrapAdminIfEnabled() {
        AppProperties.AdminBootstrap cfg = appProperties.getAdminBootstrap();
        if (!cfg.isEnabled() || !StringUtils.hasText(cfg.getEmail()) || !StringUtils.hasText(cfg.getPassword())) {
            return;
        }
        if (studentRepository.existsByEmailIgnoreCase(cfg.getEmail())) {
            return;
        }

        Student admin = new Student();
        admin.setFullName(cfg.getFullName());
        admin.setEmail(cfg.getEmail().trim().toLowerCase());
        admin.setStudentId(cfg.getStudentId());
        admin.setDepartment("Administration");
        admin.setSemester(8);
        admin.setPhoneNumber("9999900001");
        admin.setPasswordHash(passwordEncoder.encode(cfg.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        admin.setBio("Campus Cart Platform Administrator");
        studentRepository.save(admin);
        log.info("Bootstrapped admin account for {}", admin.getEmail());
    }

    private void seedDemoMarketplace() {
        String demoPasswordHash = passwordEncoder.encode("Student@123");

        Student aarav = createStudent("Aarav Sharma", "aarav.sharma@campuscart.edu", "1CC23CS001",
                "Computer Science", 6, "9876543210", demoPasswordHash,
                "Final-year CSE student selling textbooks and desk gear before graduation.");
        Student diya = createStudent("Diya Patel", "diya.patel@campuscart.edu", "1CC24EC014",
                "Electronics & Comm.", 4, "9876543211", demoPasswordHash,
                "Hostel resident looking for lab gear and study essentials.");
        Student rohan = createStudent("Rohan Verma", "rohan.verma@campuscart.edu", "1CC23ME028",
                "Mechanical Engg.", 6, "9876543212", demoPasswordHash,
                "Cycling enthusiast and mech senior.");

        Map<String, Category> categories = categoryRepository.findAll().stream()
                .collect(java.util.stream.Collectors.toMap(Category::getSlug, c -> c));

        Product p1 = createProduct(
                "Engineering Mathematics Textbook (BS Grewal)",
                "Clean 44th edition Engineering Mathematics textbook with zero torn pages and light pencil markings on 2 chapters. Ideal for 1st and 2nd year B.Tech students.",
                new BigDecimal("150.00"), new BigDecimal("650.00"),
                ProductCondition.GOOD, aarav, categories.get("books"), true,
                "math-book.svg", "/uploads/seed/math-book.svg"
        );
        Product p2 = createProduct(
                "Data Structures & Algorithms in Java",
                "Well-maintained DSA textbook covering trees, graphs, hashing, and dynamic programming. Great for semester exams and placement prep.",
                new BigDecimal("200.00"), new BigDecimal("580.00"),
                ProductCondition.LIKE_NEW, aarav, categories.get("books"), true,
                "dsa-book.svg", "/uploads/seed/dsa-book.svg"
        );
        Product p3 = createProduct(
                "Casio fx-991EX Scientific Calculator",
                "Original Casio ClassWiz scientific calculator in perfect working order with slide cover. Allowed in university exams.",
                new BigDecimal("450.00"), new BigDecimal("1295.00"),
                ProductCondition.LIKE_NEW, diya, categories.get("electronics"), true,
                "calculator.svg", "/uploads/seed/calculator.svg"
        );
        Product p4 = createProduct(
                "Cotton Lab Coat (Size M)",
                "Freshly washed white full-sleeve cotton lab coat, used for one semester in chemistry and workshop labs. No stains.",
                new BigDecimal("180.00"), new BigDecimal("450.00"),
                ProductCondition.GOOD, diya, categories.get("lab-equipment"), false,
                "lab-coat.svg", "/uploads/seed/lab-coat.svg"
        );
        Product p5 = createProduct(
                "Engineering Drawing Kit & Mini Drafter",
                "Complete Omega mini drafter with carry pouch, compass set, and French curves. Used for 1st-year Engineering Graphics.",
                new BigDecimal("250.00"), new BigDecimal("720.00"),
                ProductCondition.GOOD, rohan, categories.get("stationery"), false,
                "drawing-kit.svg", "/uploads/seed/drawing-kit.svg"
        );
        Product p6 = createProduct(
                "Hero Sprint Campus Bicycle (26T)",
                "Single-speed 26-inch campus bicycle with front basket, bell, and sturdy U-lock included. Serviced last month; rides smoothly around hostel blocks.",
                new BigDecimal("2500.00"), new BigDecimal("6800.00"),
                ProductCondition.GOOD, rohan, categories.get("cycles"), true,
                "bicycle.svg", "/uploads/seed/bicycle.svg"
        );
        Product p7 = createProduct(
                "Rechargeable LED Study Table Lamp",
                "3-brightness touch-dimmable LED desk lamp with flexible neck and USB charging cable. Great for late-night hostel study.",
                new BigDecimal("200.00"), new BigDecimal("599.00"),
                ProductCondition.LIKE_NEW, aarav, categories.get("electronics"), false,
                "table-lamp.svg", "/uploads/seed/table-lamp.svg"
        );
        Product p8 = createProduct(
                "Logitech Wireless Compact Keyboard",
                "Quiet-key compact wireless keyboard with USB receiver, ideal for coding on hostel desks or connecting to tablets.",
                new BigDecimal("350.00"), new BigDecimal("1095.00"),
                ProductCondition.LIKE_NEW, aarav, categories.get("electronics"), true,
                "keyboard.svg", "/uploads/seed/keyboard.svg"
        );

        // Seed one active conversation so Chat page has realistic history
        Conversation conv = new Conversation();
        conv.setProduct(p6);
        ConversationParticipant cp1 = new ConversationParticipant();
        cp1.setStudent(diya);
        conv.addParticipant(cp1);
        ConversationParticipant cp2 = new ConversationParticipant();
        cp2.setStudent(rohan);
        conv.addParticipant(cp2);
        Conversation savedConv = conversationRepository.save(conv);

        Message m1 = new Message();
        m1.setConversation(savedConv);
        m1.setSender(diya);
        m1.setContent("Hi Rohan! Is the Hero Sprint bicycle still available for a quick test ride near Main Library?");
        m1.setRead(true);

        Message m2 = new Message();
        m2.setConversation(savedConv);
        m2.setSender(rohan);
        m2.setContent("Yes Diya, it is available! I can bring it near the Library portico around 5 PM today.");
        m2.setRead(false);
        messageRepository.saveAll(List.of(m1, m2));

        // Seed one sample purchase request
        PurchaseRequest pr = new PurchaseRequest();
        pr.setProduct(p3);
        pr.setBuyer(aarav);
        pr.setSeller(diya);
        pr.setStatus(PurchaseRequestStatus.REQUESTED);
        pr.setBuyerNote("Would like to buy this before next week's internals. Can meet at Academic Block A.");
        purchaseRequestRepository.save(pr);

        log.info("Seeded demo students and {} sample products for Campus Cart.", 8);
    }

    private Student createStudent(
            String name, String email, String studentId, String dept,
            int sem, String phone, String hash, String bio) {
        Student s = new Student();
        s.setFullName(name);
        s.setEmail(email);
        s.setStudentId(studentId);
        s.setDepartment(dept);
        s.setSemester(sem);
        s.setPhoneNumber(phone);
        s.setPasswordHash(hash);
        s.setRole(Role.STUDENT);
        s.setEnabled(true);
        s.setBio(bio);
        return studentRepository.save(s);
    }

    private Product createProduct(
            String title, String desc, BigDecimal price, BigDecimal originalPrice,
            ProductCondition condition, Student seller, Category category,
            boolean featured, String fileName, String imageUrl) {
        Product p = new Product();
        p.setTitle(title);
        p.setDescription(desc);
        p.setPrice(price);
        p.setOriginalPrice(originalPrice);
        p.setCondition(condition);
        p.setStatus(ProductStatus.AVAILABLE);
        p.setSeller(seller);
        p.setCategory(category);
        p.setFeatured(featured);

        ProductImage img = new ProductImage();
        img.setFileName(fileName);
        img.setImageUrl(imageUrl);
        img.setContentType("image/svg+xml");
        img.setFileSize(2048L);
        img.setPrimary(true);
        img.setSortOrder(0);
        p.addImage(img);

        return productRepository.save(p);
    }
}
