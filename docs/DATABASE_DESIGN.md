# Database Design — PostgreSQL

## 1. Entity-Relationship Diagram

```mermaid
erDiagram
    STUDENTS ||--o{ PRODUCTS : sells
    CATEGORIES ||--o{ PRODUCTS : categorizes
    PRODUCTS ||--o{ PRODUCT_IMAGES : has
    STUDENTS ||--o{ WISHLISTS : saves
    PRODUCTS ||--o{ WISHLISTS : wishlisted_in
    PRODUCTS ||--o{ CONVERSATIONS : discusses
    CONVERSATIONS ||--o{ CONVERSATION_PARTICIPANTS : includes
    STUDENTS ||--o{ CONVERSATION_PARTICIPANTS : participates
    CONVERSATIONS ||--o{ MESSAGES : contains
    STUDENTS ||--o{ MESSAGES : sends
    PRODUCTS ||--o{ PURCHASE_REQUESTS : requested_for
    STUDENTS ||--o{ PURCHASE_REQUESTS : buys_or_sells
    PURCHASE_REQUESTS ||--o| MEETUPS : schedules
    PURCHASE_REQUESTS ||--o| TRANSACTIONS : settles
    PRODUCTS ||--o{ REPORTS : flagged_in
    STUDENTS ||--o{ REPORTS : submits
```

## 2. Tables & Key Constraints
1. **`students`**: `id` (PK), `email` (UNIQUE), `student_id` (UNIQUE), `password_hash`, `role` (`STUDENT`/`ADMIN`), `enabled`, timestamps.
2. **`categories`**: `id` (PK), `name` (UNIQUE), `slug` (UNIQUE), `icon_name`, `display_order`.
3. **`products`**: `id` (PK), `seller_id` (FK → `students`), `category_id` (FK → `categories`), `price` (`CHECK > 0`), `condition`, `status`, `version`.
4. **`product_images`**: `id` (PK), `product_id` (FK → `products` ON DELETE CASCADE), `image_url`, `content_type`, `file_size`, `is_primary`.
5. **`wishlists`**: `id` (PK), `student_id` (FK), `product_id` (FK), `UNIQUE(student_id, product_id)`.
6. **`conversations`** & **`conversation_participants`**: Many-to-Many mapping between `students` and `conversations` scoped to a `product_id`.
7. **`messages`**: `id` (PK), `conversation_id` (FK), `sender_id` (FK), `content`, `is_read`.
8. **`purchase_requests`**: `id` (PK), `product_id` (FK), `buyer_id` (FK), `seller_id` (FK), `status`.
9. **`meetups`**: `id` (PK), `purchase_request_id` (UNIQUE FK), `location`, `meetup_date`, `meetup_time`, `buyer_confirmed`, `seller_confirmed`, `status`.
10. **`transactions`**: `id` (PK), `purchase_request_id` (UNIQUE FK), `agreed_price`, `buyer_confirmed`, `seller_confirmed`, `status`, `completed_at`.
11. **`reports`**: `id` (PK), `product_id` (FK), `reporter_id` (FK), `reason`, `status`.

## 3. Indexes
Indexes are created in `V1__init_schema.sql` on `students(email)`, `students(student_id)`, `products(seller_id, category_id, status, price, created_at DESC)`, `wishlists(student_id)`, `messages(conversation_id, created_at)`, `purchase_requests(product_id, status)`, and `reports(status)`.
