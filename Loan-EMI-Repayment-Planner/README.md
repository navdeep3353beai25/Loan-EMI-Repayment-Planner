# Loan EMI Repayment Planner

**Project:** JAVA-P04 – Loan EMI Repayment Planner  
**Submitted by:** Navdeep Guliani  
**Technology:** Java 17, Maven, JDBC, SQLite, Java Collections, Streams and File Handling

## Overview
A Java console application to register loans, calculate reducing-balance EMIs, generate monthly schedules, record full or partial payments, identify overdue installments, prepare summaries and export schedules to CSV.

## Requirements
- JDK 17 or later
- Apache Maven 3.8+
- Internet access on the first Maven build to download SQLite JDBC

## Run
Open a terminal in the folder containing `pom.xml`, then run:
```bash
java -version
mvn -version
mvn clean compile
mvn exec:java
```
The `loanplanner.db` SQLite database is created automatically. CSV files are saved in `exports/`.

## Menu
1. Register loan
2. List loans
3. View repayment schedule
4. Record installment payment
5. Overdue installments
6. Loan summary
7. Export schedule to CSV
0. Exit

## Architecture
- `model`: Loan and Installment
- `db`: SQLite connection and schema initialization
- `repository`: JDBC persistence
- `service`: loan, schedule, payment and reporting workflows
- `util`: EMI calculation, validation, rounding and CSV export
- `ui`: console interaction

## Database tables
- `loans`: borrower and original loan details
- `installments`: monthly schedule, paid amount, balance and status
- `payments`: individual payment history entries

## GitHub upload
Create a new GitHub repository, extract this ZIP, then upload the project folder or run:
```bash
git init
git add .
git commit -m "Add Loan EMI Repayment Planner"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```
Replace the remote URL with your own repository URL.

## Academic project note
This is a local, single-user academic application, not a banking or accounting product. It does not connect to banks or payment gateways. Interest is calculated monthly on the opening outstanding balance; currency values are rounded to two decimals and the final installment is adjusted to close the balance.
