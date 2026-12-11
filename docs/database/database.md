# Database design

Three service-owned schemas:
- `finserve_customer`: customers
- `finserve_loan`: loan applications
- `finserve_emi`: EMI plans and installment rows

Loan records retain a `customerId` reference as an application-level identifier. EMI plans retain a `loanId` reference. Cross-service references are identifiers, not cross-database foreign keys, to preserve service ownership.
