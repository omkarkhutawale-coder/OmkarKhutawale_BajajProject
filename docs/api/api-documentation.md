# API Documentation

Base URL: `http://localhost:8080`

## Customer
- `POST /api/customers` – create customer; JSON: `{"fullName":"Asha Patil","email":"asha@example.com","phone":"9876543210","city":"Pune"}`
- `GET /api/customers` – list customers
- `GET /api/customers/{id}` – get customer
- `PUT /api/customers/{id}` – update customer (same JSON shape)
- `DELETE /api/customers/{id}` – delete customer

## Loan
- `POST /api/loans` – apply; JSON: `{"customerId":1,"principalAmount":150000,"annualInterestRate":12,"tenureMonths":24,"purpose":"Personal"`
- `GET /api/loans` – list
- `GET /api/loans/{id}` – details
- `GET /api/loans/customer/{customerId}` – customer loans
- `PATCH /api/loans/{id}/decision?status=APPROVED` – approve or reject

## EMI
- `POST /api/emis` – create EMI plan; JSON: `{"loanId":1,"principalAmount":150000,"annualInterestRate":12,"tenureMonths":24}`
- `GET /api/emis` – list plans
- `GET /api/emis/loan/{loanId}` – plan and installments
- `PATCH /api/emis/{id}/pay` – mark next due installment paid

Validation failures return HTTP 400; missing resources return HTTP 404. Check service logs for startup/configuration failures.
