# Project structure

```text
Loan-EMI-Repayment-Planner/
├── pom.xml
├── README.md
├── .gitignore
├── docs/PROJECT_STRUCTURE.md
└── src/main/java/com/navdeep/loanplanner/
    ├── Main.java
    ├── db/DatabaseManager.java
    ├── model/Loan.java
    ├── model/Installment.java
    ├── repository/LoanRepository.java
    ├── repository/InstallmentRepository.java
    ├── service/LoanService.java
    ├── service/ScheduleService.java
    ├── service/PaymentService.java
    ├── service/ReportingService.java
    ├── ui/ConsoleUI.java
    └── util/
        ├── LoanCalculator.java
        ├── InputValidator.java
        ├── MoneyUtil.java
        └── CsvExporter.java
```

`DatabaseManager.initialize()` creates the SQLite schema on the first application run.
