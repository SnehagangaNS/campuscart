# Software Requirements Specification (SRS)

## 1. Functional Requirements
- **FR1 — Student Registration & Authentication:** Students register with full name, college email, Student ID/USN, department, semester, phone number, and password. Passwords are hashed with BCrypt; sessions use stateless JWTs. Self-registration always assigns `STUDENT`.
- **FR2 — Product Listings & Image Upload:** Authenticated students can create, edit, mark as sold, or delete their own listings with up to 5 validated images (`.jpg`, `.jpeg`, `.png`, `.webp`, max 5 MB each).
- **FR3 — Search, Filter, Sort & Pagination:** Users can search by keyword (title/description), filter by category, condition (`NEW`, `LIKE_NEW`, `GOOD`, `FAIR`), and price range, sort by newest/oldest/price, and paginate via backend `Pageable`.
- **FR4 — Wishlist:** Students can save and remove products in their wishlist without duplicates.
- **FR5 — Buyer-Seller Chat:** Students can initiate product-scoped conversations and exchange messages with participant-only authorization.
- **FR6 — Purchase Request Lifecycle:** Buyers submit purchase requests (`REQUESTED`). Sellers can `ACCEPTED` or `REJECTED` requests. Accepting atomically reserves the product (`RESERVED`) using pessimistic database locking. Buyers/sellers can cancel (`CANCELLED`), releasing reservations if accepted.
- **FR7 — Campus Meetup Coordination:** For accepted requests, buyer and seller propose, reschedule, and confirm an on-campus location, date, and time.
- **FR8 — Dual-Party Transaction Confirmation:** After physical handover and Cash/UPI payment, both buyer and seller confirm completion to transition the request to `COMPLETED` and the product to `SOLD`.
- **FR9 — Admin Moderation:** Admins can view dashboard counts, disable/enable student accounts, remove listings, and resolve reports.

## 2. Non-Functional Requirements
- **Security:** Stateless JWT authentication, BCrypt password hashing, backend ownership checks, parameterized JPA queries, role-based access control (`hasRole('ADMIN')`).
- **Concurrency:** Pessimistic row locking (`SELECT ... FOR UPDATE`) prevents two buyers from reserving the same item simultaneously.
- **Responsiveness:** Mobile-first responsive UI built with React and Tailwind CSS.
