# Eight Computer Science Concepts — Code Mapping

This document maps each of the 8 required Computer Science concepts directly to its implementation in the Campus Cart codebase.

## 1. DBMS — Database Management Systems
- **Schema & Constraints:** `backend/src/main/resources/db/migration/V1__init_schema.sql` defines 12 normalized tables with PKs, FKs, `UNIQUE`, `CHECK`, and `NOT NULL` constraints plus B-tree indexes.
- **JOIN Queries & Relational Mapping:** `ProductRepository.findByIdWithDetails`, `ProductRepository.searchProducts`, `WishlistRepository.findByStudentIdWithProduct`, `PurchaseRequestRepository.findByBuyerIdWithDetails`, `MessageRepository.findByConversationIdWithSender`.
- **ACID Transactions:** `@Transactional` across `PurchaseRequestServiceImpl`, `TransactionServiceImpl`, `AuthServiceImpl`, and `ChatServiceImpl`.

## 2. DSA — Data Structures and Algorithms
- **`HashMap` & `HashSet`:** `CategoryServiceImpl.getAllCategoriesWithCounts()` uses a `HashMap<Long, Long>` to aggregate available product counts per category in O(N) and a `HashSet<Long>` to prevent duplicate category entries. `ProductServiceImpl.loadWishlistedProductIds()` uses a `HashSet<Long>` for O(1) wishlist lookup per product.
- **`ArrayList`:** Used across service responses (`ProductServiceImpl`, `CategoryServiceImpl`, `PurchaseRequestServiceImpl`, `ChatServiceImpl`).
- **Searching, Sorting & Pagination:** `ProductRepository.searchProducts(...)` + `PaginationUtils.buildProductPageable(...)` using Spring Data `PageRequest` and `Sort`.

## 3. Computer Networks
- **Client-Server & REST/JSON:** React SPA (`frontend/src/services/api.js`) communicates over HTTP with Spring Boot REST controllers (`com.campuscart.controller.*`) exchanging JSON payloads.
- **CORS Configuration:** `SecurityConfig.corsConfigurationSource()` restricts cross-origin requests to configured frontend origins.

## 4. Operating Systems
- **File Handling:** `LocalFileStorageService` (`com.campuscart.service.impl.LocalFileStorageService`) validates MIME types/extensions/sizes, writes uploaded images safely to `./uploads/products/`, and serves them via `WebMvcConfig`.
- **Concurrency Control & Multithreading:** `PurchaseRequestServiceImpl.acceptPurchaseRequest()` and `TransactionServiceImpl.confirmTransaction()` acquire `LockModeType.PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) via `ProductRepository.findByIdWithLock()` and `PurchaseRequestRepository.findByIdWithLock()` so concurrent requests on Tomcat worker threads cannot double-reserve the same product.

## 5. OOPS — Object-Oriented Programming
- **Inheritance:** `BaseAuditEntity` (`@MappedSuperclass`) inherited by domain entities (`Student`, `Product`, `Category`, `PurchaseRequest`, `Meetup`, `Transaction`, `Report`, `Wishlist`, `Conversation`, `Message`).
- **Encapsulation:** Private entity and DTO fields accessed via getters/setters and validated in services.
- **Abstraction & Polymorphism:** Service interfaces (`AuthService`, `ProductService`, `FileStorageService`, `PurchaseRequestService`, etc.) implemented by `*Impl` classes and injected via Spring DI.

## 6. Information Security
- **JWT & Stateless Auth:** `JwtTokenProvider` and `JwtAuthenticationFilter` validate signed HMAC-SHA tokens on every request.
- **BCrypt Hashing:** `SecurityConfig.passwordEncoder()` uses `BCryptPasswordEncoder`.
- **RBAC & Ownership Checks:** `@PreAuthorize("hasRole('ADMIN')")` on `AdminController`, `/api/admin/**` restricted in `SecurityConfig`, and seller/participant ownership checks in `ProductServiceImpl`, `ChatServiceImpl`, `PurchaseRequestServiceImpl`, and `MeetupServiceImpl`.

## 7. TOC — Theory of Computation
- **Finite State Machine (FSM):** `PurchaseRequestStateMachine` (`com.campuscart.service.PurchaseRequestStateMachine`) defines an `EnumMap` transition table for `PurchaseRequestStatus` and rejects invalid transitions with `InvalidStateTransitionException`.
- **Regular Expressions:** `ValidationPatterns` (`EMAIL_PATTERN`, `PHONE_PATTERN`, `PASSWORD_STRENGTH_PATTERN`) and `AppProperties.Campus.studentIdRegex` validate registration inputs.

```mermaid
stateDiagram-v2
    [*] --> REQUESTED : Buyer submits request
    REQUESTED --> ACCEPTED : Seller accepts (Product RESERVED)
    REQUESTED --> REJECTED : Seller rejects
    REQUESTED --> CANCELLED : Buyer cancels
    ACCEPTED --> COMPLETED : Both confirm handover (Product SOLD)
    ACCEPTED --> CANCELLED : Buyer/Seller cancels (Product AVAILABLE)
```

## 8. SEPM — Software Engineering and Project Management
- **Modular Architecture:** Layered Spring Boot backend + componentized React frontend.
- **Documentation & Testing:** Full SRS, Architecture, ER, API, and Testing docs under `docs/`, automated JUnit/Mockito/MockMvc backend tests and Vitest/RTL frontend tests.
