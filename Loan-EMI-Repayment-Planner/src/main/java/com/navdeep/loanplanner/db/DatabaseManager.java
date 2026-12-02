package com.navdeep.loanplanner.db;

import java.sql.*;

public final class DatabaseManager {
    private static final String URL = "jdbc:sqlite:loanplanner.db";
    private DatabaseManager() { }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) { s.execute("PRAGMA foreign_keys = ON"); }
        return c;
    }

    public static void initialize() throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS loans (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, borrower TEXT NOT NULL, principal REAL NOT NULL," +
                "annual_rate REAL NOT NULL, tenure_months INTEGER NOT NULL, start_date TEXT NOT NULL," +
                "emi REAL NOT NULL, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS installments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, loan_id INTEGER NOT NULL, installment_no INTEGER NOT NULL," +
                "due_date TEXT NOT NULL, principal_component REAL NOT NULL, interest_component REAL NOT NULL," +
                "total_amount REAL NOT NULL, paid_amount REAL NOT NULL DEFAULT 0, payment_date TEXT," +
                "outstanding_after REAL NOT NULL, status TEXT NOT NULL DEFAULT 'PENDING'," +
                "UNIQUE(loan_id, installment_no), FOREIGN KEY(loan_id) REFERENCES loans(id) ON DELETE CASCADE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS payments (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, installment_id INTEGER NOT NULL, amount REAL NOT NULL," +
                "payment_date TEXT NOT NULL, note TEXT, FOREIGN KEY(installment_id) REFERENCES installments(id) ON DELETE CASCADE)");
        }
    }
}
