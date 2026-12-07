# Testing Documentation

## 1. Backend Test Suite (`backend/src/test/java/com/campuscart/`)
- **`AuthServiceTest` (JUnit 5 + Mockito):**
  - Verifies student registration assigns `Role.STUDENT` and hashes password with BCrypt.
  - Verifies duplicate email, duplicate Student ID, and password mismatch throw `ConflictException` / `BadRequestException`.
- **`PurchaseRequestStateMachineTest` (JUnit 5):**
  - Verifies all valid FSM transitions (`REQUESTED → ACCEPTED/REJECTED/CANCELLED`, `ACCEPTED → COMPLETED/CANCELLED`).
  - Verifies invalid transitions (`REQUESTED → COMPLETED`, `REJECTED → ACCEPTED`, `COMPLETED → CANCELLED`) throw `InvalidStateTransitionException`.
- **`ProductServiceTest` (JUnit 5 + Mockito):**
  - Verifies non-owner edit and delete attempts throw `ForbiddenException`.
- **`CampusCartIntegrationTest` (`@SpringBootTest` + `MockMvc` + Concurrency):**
  - End-to-end API flow: registration, JWT auth, multipart product creation, search/filter/sort, wishlist duplicate rejection, chat participant authorization, purchase request acceptance, meetup proposal & confirmation, dual-party transaction completion (`SOLD`).
  - Admin authorization check (`403 Forbidden` for students, `200 OK` for `ROLE_ADMIN`).
  - Multi-threaded concurrency test (`ExecutorService` + `CountDownLatch`) proving only 1 of 2 simultaneous accept calls succeeds.

### Running Backend Tests
```powershell
cd backend
.\mvnw.cmd test
```

## 2. Frontend Test Suite (`frontend/src/__tests__/`)
- **`validators.test.js`:** Registration & product form validation rules.
- **`ProtectedRoute.test.jsx`:** Unauthenticated redirect to `/login` and non-admin redirect from `/admin`.
- **`ProductCard.test.jsx`:** Product title, INR price, discount badge, condition, and seller rendering.
- **`BrowseProductsPage.test.jsx`:** API integration rendering and error alert handling.

### Running Frontend Tests & Build
```powershell
cd frontend
npm test
npm run build
```
