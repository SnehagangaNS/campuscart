# Campus Cart — Student-Only Campus Marketplace

> **"Your Campus. Your Marketplace."**  
> Buy and sell second-hand textbooks, electronics, cycles, lab coats, and hostel essentials directly with fellow students on your campus—zero commission, on-campus meetups, and direct Cash or UPI payment.

---

## Tech Stack
- **Frontend:** React 18 (JavaScript), Vite, Tailwind CSS, React Router v6, Axios, Lucide React
- **Backend:** Java 21, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Spring Security (JWT + BCrypt), Spring Validation, Maven Wrapper
- **Database:** PostgreSQL 16 + Flyway Migrations (`V1__init_schema.sql`, `V2__seed_data.sql`)
- **Testing:** JUnit 5, Mockito, Spring MockMvc, Vitest, React Testing Library

---

## Quick Start (Windows)

### 1. Start PostgreSQL
Using Docker Compose from the repo root:
```powershell
docker compose up -d
```
*(Or configure a local PostgreSQL 16 instance matching `.env.example`.)*

### 2. Run the Backend
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
The API starts on `http://localhost:8080`. Flyway creates all 12 tables and `DataSeeder` seeds demo student accounts and 8 sample listings.

### 3. Run the Frontend
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.

---

## Demo Accounts (Seeded in `dev` profile)
| Role | Email | Password |
| --- | --- | --- |
| Student (Seller/Buyer) | `aarav.sharma@campuscart.edu` | `Student@123` |
| Student (Seller/Buyer) | `diya.patel@campuscart.edu` | `Student@123` |
| Student (Seller/Buyer) | `rohan.verma@campuscart.edu` | `Student@123` |
| Admin (from `application-dev.yml` / env) | `admin@campuscart.local` | `Admin@12345` |

---

## Running Tests
```powershell
# Backend unit, integration, and concurrency tests
cd backend
.\mvnw.cmd test

# Frontend unit/component tests and production build
cd frontend
npm test
npm run build
```

---

## Documentation
- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [Software Requirements](docs/SOFTWARE_REQUIREMENTS.md)
- [System Architecture](docs/SYSTEM_ARCHITECTURE.md)
- [Database Design & ER Diagram](docs/DATABASE_DESIGN.md)
- [REST API Documentation](docs/API_DOCUMENTATION.md)
- [CS Concepts Mapping](docs/CS_CONCEPT_MAPPING.md)
- [Testing Documentation](docs/TESTING_DOCUMENTATION.md)
- [Setup Guide](docs/SETUP_GUIDE.md)





I CREATED FOR REFERENCE ::
# Campus Cart 🛒

### Your Campus. Your Marketplace.

Campus Cart is a student-only, single-campus marketplace where students can buy and sell second-hand academic and everyday essentials within their college.

Students can list products, browse available items, communicate with sellers, send purchase requests, arrange campus meetups, and confirm handovers.

The platform is designed around direct student-to-student transactions. There is no integrated payment gateway, delivery service, or platform commission. Buyers and sellers arrange payment directly through cash or UPI.

---

## 1. Project Overview

**Project Name:** Campus Cart  
**Project Type:** Full-Stack Web Application  
**Architecture:** Client-Server Architecture  
**Target Users:** Students of one college and authorized administrators.

### Main Features

| Feature | Description |
|---|---|
| Student Registration | Students can create accounts using their college details. |
| Authentication | Secure login using JWT authentication and BCrypt password hashing. |
| Product Listings | Students can add, edit, and manage their product listings. |
| Browse Products | View products with search, filters, sorting, and pagination. |
| Categories | Browse products by category. |
| Product Details | View product information, price, condition, and seller details. |
| Wishlist | Save and remove favourite products. |
| Student Chat | Buyers and sellers can communicate about a product. |
| Purchase Requests | Buyers can send requests and sellers can accept or reject them. |
| Campus Meetups | Buyers and sellers can coordinate a physical handover on campus. |
| Handover Confirmation | Both parties confirm the handover before the product becomes SOLD. |
| Admin Dashboard | Authorized administrators can manage and moderate marketplace activity. |

### Product Categories

- Books
- Electronics
- Cycles
- Furniture
- Kitchen Essentials
- Sports
- Clothing
- Stationery
- Lab Equipment
- Other

---

## 2. Technology Stack

### Frontend

- React.js
- JavaScript
- HTML5
- CSS3
- Tailwind CSS
- Vite
- Axios
- React Router

### Backend

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- JWT
- BCrypt
- Maven

### Database

- PostgreSQL 16
- Hibernate / JPA
- Flyway Database Migrations

### Development and Testing

- Git and GitHub
- Docker Compose
- JUnit
- Mockito
- MockMvc
- React Testing Library / Vitest

---

## 3. Project Architecture

Campus Cart follows a client-server architecture.

```text
                 CAMPUS CART
                      |
          +-----------+-----------+
          |                       |
      FRONTEND                 BACKEND
          |                       |
      React.js               Spring Boot
      JavaScript                  |
      Tailwind CSS          REST Controllers
          |                       |
      Axios / HTTP           Service Layer
          |                       |
          +------ REST API -------+
                                  |
                          Repository Layer
                                  |
                              Hibernate
                                  |
                             PostgreSQL
```

### Request Flow

1. The student interacts with the React frontend.
2. Axios sends an HTTP request to the Spring Boot REST API.
3. The controller receives and validates the request.
4. The service layer executes the business logic.
5. The repository layer communicates with PostgreSQL.
6. The backend returns a JSON response.
7. React updates the interface.

---

## 4. Folder Structure

```text
CAMPUSCART/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/campuscart/
│   │   │   │   ├── config/
│   │   │   │   ├── security/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   ├── dto/
│   │   │   │   ├── mapper/
│   │   │   │   ├── service/
│   │   │   │   ├── controller/
│   │   │   │   ├── exception/
│   │   │   │   ├── validation/
│   │   │   │   └── util/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── application.yml
│   │   │
│   │   └── test/
│   │
│   ├── uploads/
│   ├── pom.xml
│   └── mvnw.cmd
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── context/
│   │   ├── services/
│   │   ├── hooks/
│   │   ├── routes/
│   │   ├── utils/
│   │   └── __tests__/
│   │
│   ├── package.json
│   └── vite.config.js
│
├── docs/
│   ├── PROJECT_OVERVIEW.md
│   ├── SOFTWARE_REQUIREMENTS.md
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   ├── API_DOCUMENTATION.md
│   ├── CS_CONCEPT_MAPPING.md
│   ├── TESTING_DOCUMENTATION.md
│   └── SETUP_GUIDE.md
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

---

## 5. Prerequisites

Install the following software before running Campus Cart:

| Software | Required Version |
|---|---|
| Java JDK | 21 |
| Node.js | Compatible with the project's Vite version |
| npm | Installed with Node.js |
| PostgreSQL | 16 |
| Docker Desktop | Recommended for database setup |
| Git | Latest stable version |
| VS Code | Recommended editor |

Check the installations:

```powershell
java -version
node -v
npm -v
git --version
docker --version
```

Make sure Java 21 is being used for the backend.

---

## 6. Clone the Repository

Open a terminal and run:

```powershell
git clone https://github.com/YOUR_GITHUB_USERNAME/campuscart.git
```

Move into the project:

```powershell
cd campuscart
```

Open it in VS Code:

```powershell
code .
```

Replace `YOUR_GITHUB_USERNAME` with the GitHub account that owns this repository.

---

## 7. Environment Configuration

The project contains an `.env.example` file.

Create your local environment file:

```powershell
Copy-Item .env.example .env
```

Open `.env` and configure the database credentials and other required environment variables.

Use the variable names and format already provided in `.env.example`.

**Important:** Never commit your actual `.env` file to GitHub.

---

## 8. Start the Database

Make sure Docker Desktop is running.

From the project root, execute:

```powershell
docker compose up -d
```

Verify the containers:

```powershell
docker compose ps
```

PostgreSQL should be running before starting the backend.

If you prefer using an existing local PostgreSQL 16 installation, configure the database credentials to match the backend configuration instead.

---

## 9. Start the Backend

Open a new terminal:

```powershell
cd backend
```

Run the Spring Boot application:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### Database Initialization

Flyway manages database schema migrations.

The existing migration files are:

- `V1__init_schema.sql` – Initial database schema.
- `V2__seed_data.sql` – Sample data.

Flyway executes pending migrations when the backend starts, according to the configured application profile.

Do not manually recreate the tables if migrations have already run.

---

## 10. Start the Frontend

Open another terminal:

```powershell
cd frontend
```

Install dependencies:

```powershell
npm install
```

Start the Vite development server:

```powershell
npm run dev
```

Open the application in your browser:

```text
http://localhost:5173
```

Keep both the backend and frontend terminals running while using the application.

---

## 11. Demo Accounts

The development configuration includes seeded demo student accounts.

| Account | Email | Password |
|---|---|---|
| Student 1 | aarav.sharma@campuscart.edu | Student@123 |
| Student 2 | diya.patel@campuscart.edu | Student@123 |
| Student 3 | rohan.verma@campuscart.edu | Student@123 |

These credentials are intended only for local development and demonstration. They must not be used as production credentials.

Admin access is configured separately through the development bootstrap configuration. Do not expose administrator credentials in a public repository.

If login fails, check that the correct development profile and database seed configuration are active.

---

## 12. Purchase Request Workflow

One of the main features of Campus Cart is the complete buyer-seller workflow.

```text
        PRODUCT AVAILABLE
                |
                v
       BUYER SENDS REQUEST
                |
                v
          REQUESTED
                |
        +-------+-------+
        |               |
        v               v
     ACCEPTED         REJECTED
        |
        v
   MEETUP SCHEDULED
        |
        v
   PHYSICAL HANDOVER
        |
        v
 BOTH PARTIES CONFIRM
        |
        v
       COMPLETED
        |
        v
    PRODUCT SOLD
```

### Important Business Rules

- Only authenticated students can participate.
- Students can manage their own listings.
- Sellers can accept or reject purchase requests.
- Only one buyer can successfully reserve a product at a time.
- Concurrent acceptance is controlled using database locking.
- Both parties must confirm the handover before the transaction is completed.
- No online payment gateway is integrated.
- Payment is arranged directly between students through cash or UPI.
- No delivery or shipping service is provided.

---

## 13. Database Design

The application uses PostgreSQL with relational database tables.

The main tables include:

1. `students`
2. `categories`
3. `products`
4. `product_images`
5. `wishlists`
6. `conversations`
7. `conversation_participants`
8. `messages`
9. `purchase_requests`
10. `meetups`
11. `transactions`
12. `reports`

Relationships are maintained using primary keys, foreign keys, constraints, and JPA entity mappings.

For detailed database information, refer to:

`docs/DATABASE_DESIGN.md`

---

## 14. Academic Concepts Implemented

Campus Cart demonstrates concepts from several computer science subjects.

| Subject | Implementation |
|---|---|
| DBMS | Relational tables, primary keys, foreign keys, joins, constraints, indexing, and transactions |
| Data Structures and Algorithms | ArrayList, HashMap, HashSet, searching, sorting, and pagination |
| Computer Networks | Client-server architecture, HTTP/HTTPS, REST APIs, JSON, and TCP/IP |
| Operating Systems | File handling, concurrent requests, JVM, and database locking |
| OOPS | Encapsulation, abstraction, inheritance, and polymorphism |
| Information Security | JWT, BCrypt, role-based access, input validation, and ownership checks |
| Theory of Computation | Finite-state machine for purchase request transitions and regular-expression validation |
| Software Engineering and Project Management | Modular architecture, requirement analysis, testing, debugging, and Git-based collaboration |

For a detailed explanation, refer to:

`docs/CS_CONCEPT_MAPPING.md`

---

## 15. Running Tests

### Backend Tests

From the backend directory:

```powershell
.\mvnw.cmd test
```

### Frontend Tests

From the frontend directory:

```powershell
npm test
```

### Frontend Production Build

```powershell
npm run build
```

Run the tests after making changes to ensure existing functionality is not broken.

---

## 16. Troubleshooting

### Problem 1: PostgreSQL connection refused

Check whether Docker Desktop is running:

```powershell
docker compose ps
```

If necessary, start the database:

```powershell
docker compose up -d
```

Check the database name, username, password, and port against the backend configuration.

### Problem 2: Backend does not start

Check Java:

```powershell
java -version
```

The required version is Java 21.

Also check the backend application configuration and terminal error messages.

### Problem 3: Frontend cannot connect to backend

Verify:

- Backend is running on port `8080`.
- Frontend is running on port `5173`.
- The API base URL is configured correctly.
- CORS settings permit the frontend origin.
- Authentication tokens are being handled correctly.

### Problem 4: Products are not displayed

Check:

- PostgreSQL is running.
- Flyway migrations completed successfully.
- Sample products exist in the database.
- Product listing API works.
- Frontend API configuration is correct.

### Problem 5: Port already in use

Stop the process using the port or change the relevant application configuration to use an available port.

---

## 17. Documentation

More detailed project documentation is available in the `docs/` folder.

| Document | Purpose |
|---|---|
| PROJECT_OVERVIEW.md | Project introduction and scope |
| SOFTWARE_REQUIREMENTS.md | Functional and non-functional requirements |
| SYSTEM_ARCHITECTURE.md | System architecture |
| DATABASE_DESIGN.md | Database tables and relationships |
| API_DOCUMENTATION.md | Backend API information |
| CS_CONCEPT_MAPPING.md | Academic subject mapping |
| TESTING_DOCUMENTATION.md | Testing details |
| SETUP_GUIDE.md | Detailed setup instructions |

---

## 18. Project Scope and Limitations

Campus Cart is designed for a single college.

The following features are intentionally outside the current project scope:

- Online payment gateway integration.
- Product delivery or shipping.
- Multiple-college marketplace support.
- Platform commissions.
- External commercial seller accounts.

Transactions are arranged directly between students through physical campus meetups.

---

## 19. Future Enhancements

Potential future improvements include:

- Email verification using college email addresses.
- Real-time chat using WebSockets.
- Product recommendation system.
- Notifications for purchase requests.
- Improved reporting and moderation.
- More detailed transaction history.

These are potential enhancements and are not claimed as completed features.

---

## 20. Team Collaboration

For development collaboration:

1. Clone the repository.
2. Read this README before making changes.
3. Configure the local environment.
4. Create a separate Git branch for new features.
5. Test both frontend and backend after changes.
6. Commit changes with meaningful messages.
7. Push the branch and create a pull request.

Example:

```bash
git checkout -b feature/your-feature-name

git add .

git commit -m "Add your feature description"

git push origin feature/your-feature-name
```

Avoid directly changing the `main` branch when working collaboratively.

---

## 21. Authors

**Campus Cart Development Team**

A student-focused marketplace project built to apply full-stack development and core computer science concepts to a practical campus problem.

---

### Campus Cart

**Your Campus. Your Marketplace.**

Built for students, by students. 🛒