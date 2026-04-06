# Finance Dashboard Backend

A Spring Boot 3 REST API backend for a role-based finance dashboard system.

---

## Tech Stack

| Layer       | Technology                    |
|-------------|-------------------------------|
| Framework   | Spring Boot 3.2.4             |
| Language    | Java 17                       |
| Database    | PostgreSQL                    |
| Security    | Spring Security + JWT (jjwt)  |
| Build Tool  | Maven                         |
| ORM         | Spring Data JPA / Hibernate   |

---

## Project Structure

```
src/main/java/com/finance/dashboard/
├── config/
│   ├── JwtAuthFilter.java          # JWT token extraction & validation per request
│   └── SecurityConfig.java         # Role-based route protection, BCrypt, AuthManager
├── controllers/
│   ├── AuthController.java         # POST /api/auth/login
│   ├── UserController.java         # CRUD /api/users (ADMIN only)
│   ├── FinancialRecordController.java  # CRUD /api/records
│   └── DashboardController.java    # GET /api/dashboard/summary
├── dtos/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── CreateUserRequest.java
│   │   ├── UpdateUserRequest.java
│   │   └── FinancialRecordRequest.java
│   └── response/
│       ├── ApiResponse.java        # Universal wrapper {statusCode, message, data}
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── FinancialRecordResponse.java
│       └── DashboardSummaryResponse.java
├── entities/
│   ├── User.java                   # Implements UserDetails
│   ├── FinancialRecord.java        # Soft-delete via deleted flag
│   ├── Role.java                   # VIEWER | ANALYST | ADMIN
│   ├── UserStatus.java             # ACTIVE | INACTIVE
│   └── RecordType.java             # INCOME | EXPENSE
├── exceptions/
│   ├── IdNotFoundException.java
│   ├── NoRecordAvailableException.java
│   ├── InvalidFieldPassedException.java
│   ├── DuplicateResourceException.java
│   ├── UnauthorizedAccessException.java
│   └── GlobalExceptionHandler.java # @ControllerAdvice for all exceptions
├── repositories/
│   ├── UserRepository.java
│   └── FinancialRecordRepository.java  # Custom @Query for filters + analytics
└── services/
    ├── JwtService.java
    ├── AuthService.java
    ├── UserService.java            # Implements UserDetailsService
    ├── FinancialRecordService.java
    └── DashboardService.java       # Aggregation logic for summary APIs
```

---

## Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- IntelliJ IDEA (recommended)

---

## Setup Instructions

### 1. Create PostgreSQL Database

```sql
CREATE DATABASE finance_db;
```

### 2. Configure Database Credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_db
spring.datasource.username=YOUR_PG_USERNAME
spring.datasource.password=YOUR_PG_PASSWORD
```

### 3. Run the Application

**In IntelliJ:**
1. Open the project (File → Open → select the `finance-dashboard` folder)
2. Wait for Maven to download dependencies
3. Run `FinanceDashboardApplication.java`

**Via Maven:**
```bash
mvn spring-boot:run
```

The schema (`users`, `financial_records` tables) is auto-created on first run via `schema.sql`.

---

## Default Admin Account

A default admin is seeded automatically:

| Field    | Value              |
|----------|--------------------|
| Username | `admin`            |
| Password | `Admin@1234`       |
| Role     | `ADMIN`            |

---

## Role Permissions

| Endpoint                    | VIEWER | ANALYST | ADMIN |
|-----------------------------|--------|---------|-------|
| `POST /api/auth/login`      | ✅     | ✅      | ✅    |
| `GET /api/records`          | ✅     | ✅      | ✅    |
| `GET /api/records/{id}`     | ✅     | ✅      | ✅    |
| `POST /api/records`         | ❌     | ✅      | ✅    |
| `PUT /api/records/{id}`     | ❌     | ✅      | ✅    |
| `DELETE /api/records/{id}`  | ❌     | ❌      | ✅    |
| `GET /api/dashboard/summary`| ❌     | ✅      | ✅    |
| `GET /api/users`            | ❌     | ❌      | ✅    |
| `POST /api/users`           | ❌     | ❌      | ✅    |
| `PUT /api/users/{id}`       | ❌     | ❌      | ✅    |
| `DELETE /api/users/{id}`    | ❌     | ❌      | ✅    |

---

## API Reference

### Authentication

#### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Admin@1234"
}
```

All subsequent requests require:
```
Authorization: Bearer <token>
```

---

### Users (ADMIN only)

| Method | Endpoint         | Description              |
|--------|------------------|--------------------------|
| POST   | `/api/users`     | Create user              |
| GET    | `/api/users`     | List users (paginated)   |
| GET    | `/api/users/{id}`| Get user by ID           |
| PUT    | `/api/users/{id}`| Update role/status       |
| DELETE | `/api/users/{id}`| Deactivate user          |

**Create user body:**
```json
{
  "username": "john",
  "email": "john@example.com",
  "password": "Password1@",
  "role": "ANALYST"
}
```

**Update user body:**
```json
{
  "role": "VIEWER",
  "status": "INACTIVE"
}
```

---

### Financial Records

| Method | Endpoint            | Description                   |
|--------|---------------------|-------------------------------|
| POST   | `/api/records`      | Create record (ANALYST+)      |
| GET    | `/api/records`      | List with filters (all roles) |
| GET    | `/api/records/{id}` | Get by ID (all roles)         |
| PUT    | `/api/records/{id}` | Update record (ANALYST+)      |
| DELETE | `/api/records/{id}` | Soft-delete (ADMIN only)      |

**Create/Update record body:**
```json
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "recordDate": "2024-03-15",
  "notes": "March salary"
}
```

**GET /api/records query params:**
| Param       | Type        | Example            |
|-------------|-------------|--------------------|
| `type`      | INCOME/EXPENSE | `?type=INCOME`  |
| `category`  | string      | `?category=Salary` |
| `startDate` | yyyy-MM-dd  | `?startDate=2024-01-01` |
| `endDate`   | yyyy-MM-dd  | `?endDate=2024-03-31`   |
| `page`      | int         | `?page=0`          |
| `size`      | int         | `?size=10`         |
| `sortBy`    | field name  | `?sortBy=recordDate` |
| `direction` | asc/desc    | `?direction=desc`  |

---

### Dashboard (ANALYST + ADMIN)

```
GET /api/dashboard/summary?recentLimit=10&trendMonths=6
```

**Response includes:**
- `totalIncome` — sum of all income records
- `totalExpenses` — sum of all expense records
- `netBalance` — income minus expenses
- `incomeByCategory` — map of category → total
- `expenseByCategory` — map of category → total
- `monthlyTrends` — last N months with income/expense/net per month
- `recentActivity` — latest N records

---

## Standard API Response Format

All responses use a consistent envelope:

```json
{
  "statusCode": 200,
  "message": "Records fetched successfully",
  "data": { ... }
}
```

Error example:
```json
{
  "statusCode": 404,
  "message": "Financial record not found with id: 99",
  "data": "Failure"
}
```

Validation error example:
```json
{
  "statusCode": 400,
  "message": "Validation failed",
  "data": {
    "amount": "Amount must be greater than 0",
    "category": "Category is required"
  }
}
```

---

## Assumptions & Design Decisions

1. **Soft delete** — records and users are never hard-deleted. Records use a `deleted` flag; users are set to `INACTIVE`.
2. **Schema auto-creation** — `schema.sql` runs on startup with `IF NOT EXISTS`, safe to re-run.
3. **JWT stateless auth** — no sessions; each request is independently authenticated.
4. **ANALYST can write records** — based on the scenario where analysts manage financial data but not users.
5. **Future dates rejected** — `recordDate` cannot be in the future (enforced in service layer).
6. **Password hashing** — BCrypt with strength 12.
7. **Default admin password** — `Admin@1234`. Change before production use.
