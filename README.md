# FinServe – Digital Loan & EMI Management System

Educational enterprise-style full-stack project using Java 17, Spring Boot, Spring Cloud, Angular and MySQL.

## Included services
| Component | Port | Responsibility |
|---|---:|---|
| Eureka Server | 8761 | Service discovery |
| API Gateway | 8080 | Single API entry point |
| Customer Service | 8081 | Customer CRUD |
| Loan Service | 8082 | Loan applications and decisions |
| EMI Service | 8083 | EMI schedules and repayment status |
| Angular UI | 4200 | Web interface |

Each business service owns a separate MySQL database/schema. The project uses fictional data only.

## Prerequisites
- JDK 17+
- Maven 3.9+
- Node.js 22+ and npm
- Angular CLI (optional; `npx ng` is used)
- MySQL 8+
- Postman (recommended)

## Configure MySQL
Create three databases:
```sql
CREATE DATABASE finserve_customer;
CREATE DATABASE finserve_loan;
CREATE DATABASE finserve_emi;
```
Set environment variables before starting services, or update each service's `application.properties`:
- `DB_HOST` (default localhost)
- `DB_PORT` (default 3306)
- `DB_USER` (default root)
- `DB_PASSWORD` (set your local MySQL password)
Do not commit real passwords.

## Start order
Open separate terminals from the repository root. Start Eureka first, then business services, then gateway:
```powershell
cd backend/service-registry; mvn spring-boot:run
cd backend/customer-service; mvn spring-boot:run
cd backend/loan-service; mvn spring-boot:run
cd backend/emi-service; mvn spring-boot:run
cd backend/api-gateway; mvn spring-boot:run
```
Then start Angular:
```powershell
cd frontend/angular-app
npm install
npm start
```
Open http://localhost:4200. Gateway: http://localhost:8080. Eureka dashboard: http://localhost:8761.

## API overview (through gateway)
- `GET/POST /api/customers`
- `GET/PUT/DELETE /api/customers/{id}`
- `GET/POST /api/loans`
- `GET /api/loans/{id}`
- `GET /api/loans/customer/{customerId}`
- `PATCH /api/loans/{id}/decision?status=APPROVED|REJECTED`
- `GET/POST /api/emis`
- `GET /api/emis/loan/{loanId}`
- `PATCH /api/emis/{id}/pay`

The EMI service creates an amortization schedule when an EMI plan is created. This educational version records repayment status; it does not process real money.

## Notes
- This repository is a learning starter implementation. Run the included manual test cases and verify local configuration on your machine.
- No real customer or financial data is included.
- Authentication, production-grade authorization, payment-provider integration, audit trails and regulatory controls are future enhancements, not implemented features.
