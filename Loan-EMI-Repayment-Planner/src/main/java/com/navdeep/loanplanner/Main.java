package com.navdeep.loanplanner;

import com.navdeep.loanplanner.db.DatabaseManager;
import com.navdeep.loanplanner.repository.*;
import com.navdeep.loanplanner.service.*;
import com.navdeep.loanplanner.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseManager.initialize();
            LoanRepository loans = new LoanRepository();
            InstallmentRepository installments = new InstallmentRepository();
            LoanService loanService = new LoanService(loans);
            ScheduleService scheduleService = new ScheduleService(loans, installments);
            PaymentService paymentService = new PaymentService(installments);
            ReportingService reportingService = new ReportingService(loans, installments);
            new ConsoleUI(loanService, scheduleService, paymentService, reportingService).start();
        } catch (Exception e) {
            System.err.println("Unable to start application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
