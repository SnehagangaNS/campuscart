# Setup Guide (Windows Local Execution)

## 1. Prerequisites
- **Java 21** (Temurin / OpenJDK 21)
- **Node.js 20+** and **npm 10+**
- **PostgreSQL 16** (local installation OR Docker Desktop with `docker-compose.yml`)
- **Maven:** Included via `backend\mvnw.cmd` (no global Maven installation required)

## 2. PostgreSQL Database Setup
### Option A — Docker Compose (Recommended)
From the project root (`d:\CAMPUSCART`):
```powershell
docker compose up -d
```
This starts PostgreSQL 16 on `localhost:5432` with database `campuscart`, user `campuscart_user`, password `campuscart_dev_pass`.

### Option B — Local PostgreSQL Installation
Create the database and user in `psql` or pgAdmin:
```sql
CREATE USER campuscart_user WITH PASSWORD 'campuscart_dev_pass';
CREATE DATABASE campuscart OWNER campuscart_user;
```

## 3. Environment Variables
Copy `.env.example` to `.env` (or set the variables in your shell) and update any secrets before production use.

## 4. Run Backend (Spring Boot 3)
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
Flyway automatically runs `V1__init_schema.sql` and `V2__seed_data.sql`, and `DataSeeder` populates sample demo students and 8 sample product listings.

## 5. Run Frontend (React + Vite)
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser. Vite proxies `/api` and `/uploads` requests to `http://localhost:8080`.
