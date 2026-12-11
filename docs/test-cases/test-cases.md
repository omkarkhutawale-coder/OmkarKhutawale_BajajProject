# Manual Test Cases

| ID | Scenario | Steps | Expected result |
|---|---|---|---|
| TC01 | Create customer | POST valid customer | 201 and generated ID |
| TC02 | Invalid email | POST invalid email | 400 validation response |
| TC03 | List customers | GET customers | 200 and array |
| TC04 | Update customer | PUT existing ID | Updated customer |
| TC05 | Missing customer | GET unknown ID | 404 |
| TC06 | Apply loan | POST valid loan | 201, status PENDING |
| TC07 | Invalid loan amount | POST negative amount | 400 |
| TC08 | Approve loan | PATCH decision APPROVED | Status APPROVED |
| TC09 | Create EMI plan | POST valid plan | 201 and installment schedule |
| TC10 | Pay installment | PATCH /{id}/pay | One unpaid installment becomes PAID |
| TC11 | Persistence | Restart service, GET saved item | Previously saved data remains |
| TC12 | Gateway route | GET /api/customers | Customer service response |
