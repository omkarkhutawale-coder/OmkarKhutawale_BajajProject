# Execution Guide (Windows PowerShell)

1. Install JDK 17+, Maven, Node.js 22+, MySQL 8+.
2. Create the three schemas shown in the root README.
3. Set `$env:DB_USER="root"` and `$env:DB_PASSWORD="your-local-password"` in each terminal (or configure application.properties).
4. Start Eureka, customer, loan, EMI, gateway in separate terminals, in that order.
5. Start Angular using `npm install` then `npm start`.
6. Verify Eureka at `http://localhost:8761`, Angular at `http://localhost:4200`, gateway at `http://localhost:8080`.
7. Stop each process with Ctrl+C.
