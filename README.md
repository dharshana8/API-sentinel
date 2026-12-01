# API Sentinel

**API Sentinel** is a full-stack **API Rate Limiting & Usage Monitoring Platform** built with **Java 17**, **Spring Boot 4.2.0**, **MySQL**, **Redis (Token Bucket Algorithm)**, and **React + Vite**.

---

## Key Features

- **User Authentication & Security**
  - Developer registration and login with BCrypt password hashing.
  - Stateless JWT authentication (`Authorization: Bearer <token>`).
  - Redis-backed brute-force login protection (5 failed attempts -> 15-minute lockout).
  - Role-based access control (`DEVELOPER`, `ADMIN`).
- **API Key Lifecycle Management**
  - Cryptographically random `sk_...` API key generation (`SecureRandom`, 256-bit).
  - Only SHA-256 hashes are persisted in MySQL; plaintext keys are returned once at creation.
  - Configurable expiration (`0` = never expires, up to `365` days) and instant revocation.
- **Distributed Rate Limiting (Redis Token Bucket)**
  - Atomic Redis Lua script enforcing token bucket capacity and refill rate per API key.
  - Standard rate-limit response headers: `X-RateLimit-Limit`, `X-RateLimit-Remaining`, `X-RateLimit-Reset`, and `Retry-After` on `429 Too Many Requests`.
- **Usage Tracking & Analytics**
  - Every `/api/client/**` request (including `429` throttled requests) is logged to MySQL.
  - Aggregated summary, daily/weekly/monthly stats, per-API-key breakdown, top endpoints, and filterable request history.
- **Developer Dashboard (React + Vite)**
  - Login / Signup flows, Overview metrics, API Key generation/copy/revocation, and live Usage Analytics.
- **OpenAPI / Swagger UI**
  - Interactive API documentation at `/swagger-ui.html`.

---

## Architecture

```
Client / React Frontend (http://localhost:5173)
        │
        ├── JWT Auth (/api/auth/**, /api/keys/**, /api/analytics/**)
        │       └── JwtAuthenticationFilter -> Controllers -> Services -> MySQL
        │
        └── API Key Protected (/api/client/** via X-API-KEY)
                ├── 1. ApiKeyAuthenticationFilter (SHA-256 lookup + active & expiry check)
                ├── 2. UsageTrackingFilter (records request & final HTTP status in MySQL)
                ├── 3. RateLimitingFilter (atomic Redis Lua Token Bucket on port 6380)
                └── 4. ClientApiController
```

---

## Prerequisites

- **Java 17**
- **Maven** (or included `./mvnw` / `mvnw.cmd`)
- **MySQL 8.x** (running on `localhost:3306`)
- **Docker** (for dedicated Redis container on host port `6380`)
- **Node.js 18+** and **npm**

---

## Setup Instructions

### 1. Start Dedicated Redis Container (Port 6380)

```bash
docker run -d --name api-sentinel-redis -p 6380:6379 redis:7.2
```

### 2. Configure Environment Variables

Copy `.env.example` to `.env` (never commit `.env`):

```powershell
# Backend
Copy-Item .env.example .env

# Frontend (optional, defaults to http://localhost:8080)
Copy-Item frontend\.env.example frontend\.env
```

Set the required backend environment variables in Windows PowerShell before running the backend:

```powershell
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_base64_encoded_256_bit_secret"
```

To generate a secure Base64-encoded 256-bit `JWT_SECRET` in PowerShell:

```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object { [byte](Get-Random -Minimum 0 -Maximum 256) }))
```

> All optional variables (`DB_URL`, `DB_USERNAME`, `REDIS_HOST`, `REDIS_PORT`, `JWT_EXPIRATION`, `CORS_ALLOWED_ORIGINS`, `RATE_LIMIT_CAPACITY`, `RATE_LIMIT_REFILL_TOKENS`, `RATE_LIMIT_REFILL_DURATION_SECONDS`) have defaults in `src/main/resources/application.properties`.

### 3. Run the Backend

```powershell
cd api-sentinel
.\mvnw.cmd spring-boot:run
```

The backend starts on `http://localhost:8080`.

### 4. Run the Frontend

```powershell
cd api-sentinel\frontend
npm install
npm run dev
```

The frontend starts on `http://localhost:5173`.

---

## Running Tests & Builds

### Backend Tests

```powershell
cd api-sentinel
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_base64_encoded_256_bit_secret"
.\mvnw.cmd test
```

### Frontend Lint & Production Build

```powershell
cd api-sentinel\frontend
npm run lint
npm run build
```

---

## API Documentation

Once the backend is running, open Swagger UI in your browser:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

### Main Endpoint Groups

| Group | Base Path | Auth |
| --- | --- | --- |
| Authentication | `/api/auth/register`, `/api/auth/login` | Public |
| API Key Management | `/api/keys/**` | `Authorization: Bearer <JWT>` |
| Usage Analytics | `/api/analytics/**` | `Authorization: Bearer <JWT>` |
| Protected Client APIs | `/api/client/**` | `X-API-KEY: sk_...` |
| JWT Verification Test | `/api/test/secure` | `Authorization: Bearer <JWT>` |
