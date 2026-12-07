# System Architecture

## 1. Client-Server Architecture
Campus Cart follows a 3-tier client-server architecture:
1. **Presentation Tier (React + Vite + Tailwind CSS):** Single-page application communicating over HTTP/JSON via Axios with JWT bearer headers.
2. **Application Tier (Spring Boot 3 + Java 21):** Layered architecture (`Controller → Service → Repository → Entity`) with Spring Security, Bean Validation, and local file storage for uploaded images.
3. **Data Tier (PostgreSQL + Flyway):** Normalized relational schema managed by Flyway migrations (`V1__init_schema.sql`, `V2__seed_data.sql`).

```mermaid
flowchart LR
    Browser["React SPA (Vite + Tailwind)"] -->|"HTTP/JSON + JWT (REST API)"| Security["Spring Security + JWT Filter"]
    Security --> Controllers["REST Controllers (/api/*)"]
    Controllers --> Services["Business Services + FSM + Locks"]
    Services --> Repos["Spring Data JPA Repositories"]
    Services --> Storage["Local File Storage (/uploads)"]
    Repos --> Postgres[("PostgreSQL Database")]
```

## 2. Use-Case Diagram

```mermaid
flowchart TD
    Student(["Student"])
    Admin(["Admin"])

    UC1["Register / Login (JWT)"]
    UC2["Browse, Search & Filter Products"]
    UC3["Create / Edit / Delete Listing"]
    UC4["Manage Wishlist"]
    UC5["Chat with Buyer / Seller"]
    UC6["Submit / Accept / Reject Purchase Request"]
    UC7["Schedule & Confirm Campus Meetup"]
    UC8["Confirm Handover & Mark Sold"]
    UC9["Report Inappropriate Listing"]
    UC10["Moderate Students, Listings & Reports"]

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5
    Student --> UC6
    Student --> UC7
    Student --> UC8
    Student --> UC9

    Admin --> UC1
    Admin --> UC10
```
