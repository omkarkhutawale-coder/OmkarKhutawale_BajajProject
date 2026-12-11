# Architecture

Angular (4200) -> Spring Cloud Gateway (8080) -> Eureka-discovered services:
- Customer Service (8081) -> `finserve_customer`
- Loan Service (8082) -> `finserve_loan`
- EMI Service (8083) -> `finserve_emi`

Eureka Server (8761) provides service registration/discovery. Each service follows Controller -> Service -> Repository -> MySQL. Each service owns its schema; no service directly reads another service's tables.
