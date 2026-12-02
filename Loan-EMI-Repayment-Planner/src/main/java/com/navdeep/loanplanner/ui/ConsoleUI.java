package com.navdeep.loanplanner.ui;

import com.navdeep.loanplanner.model.*;
import com.navdeep.loanplanner.service.*;
import com.navdeep.loanplanner.util.*;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class ConsoleUI {
    private final LoanService loanService;
    private final ScheduleService scheduleService;
    private final PaymentService paymentService;
    private final ReportingService reportingService;
    private final Scanner in=new Scanner(System.in);

    public ConsoleUI(LoanService l,ScheduleService s,PaymentService p,ReportingService r){
        loanService=l; scheduleService=s; paymentService=p; reportingService=r;
    }
    public void start(){
        System.out.println("\n====================================\n     LOAN EMI REPAYMENT PLANNER\n====================================");
        boolean run=true;
        while(run){
            menu(); String choice=prompt("Enter your choice: ");
            try{
                switch(choice){
                    case "1" -> registerLoan();
                    case "2" -> listLoans();
                    case "3" -> viewSchedule();
                    case "4" -> recordPayment();
                    case "5" -> overdue();
                    case "6" -> summary();
                    case "7" -> export();
                    case "0" -> {run=false; System.out.println("Thank you for using the planner.");}
                    default -> System.out.println("Invalid choice. Select an option from 0 to 7.");
                }
            }catch(Exception e){System.out.println("Operation could not be completed: "+e.getMessage());}
        }
        in.close();
    }
    private void menu(){
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Register loan\n2. List loans\n3. View repayment schedule");
        System.out.println("4. Record installment payment\n5. Overdue installments");
        System.out.println("6. Loan summary\n7. Export schedule to CSV\n0. Exit");
        System.out.println("-----------------------------------------");
    }
    private void registerLoan() throws SQLException {
        System.out.println("\n--- Register New Loan ---");
        String name=prompt("Borrower name: "); double principal=readDouble("Principal amount: ");
        double rate=readDouble("Annual interest rate (%): "); int months=readInt("Tenure in months: ");
        LocalDate date=readDate("Loan start date (YYYY-MM-DD): ");
        Loan loan=loanService.register(name,principal,rate,months,date);
        scheduleService.createSchedule(loan);
        System.out.println("Loan registered. ID: "+loan.getId());
        System.out.println("Monthly EMI: "+MoneyUtil.format(loan.getEmi()));
        System.out.println("Installments generated: "+loan.getTenureMonths());
    }
    private void listLoans() throws SQLException {
        List<Loan> rows=reportingService.getLoansSortedByBorrower();
        if(rows.isEmpty()){System.out.println("No loan records found.");return;}
        System.out.printf("%-6s %-22s %-15s %-9s %-8s %-14s%n","ID","Borrower","Principal","Rate","Months","EMI");
        for(Loan x:rows) System.out.printf("%-6d %-22s %-15s %-9.2f %-8d %-14s%n",
            x.getId(),shorten(x.getBorrowerName(),21),MoneyUtil.format(x.getPrincipal()),
            x.getAnnualInterestRate(),x.getTenureMonths(),MoneyUtil.format(x.getEmi()));
    }
    private void viewSchedule() throws SQLException {printSchedule(scheduleService.getSchedule(readInt("Enter loan ID: ")));}
    private void recordPayment() throws SQLException {
        int id=readInt("Enter installment ID (shown in schedule): ");
        double amount=readDouble("Payment amount: "); String note=prompt("Payment note (optional): ");
        paymentService.pay(id,amount,note); System.out.println("Payment recorded successfully.");
    }
    private void overdue() throws SQLException {
        List<Installment> rows=reportingService.getOverdue();
        if(rows.isEmpty()){System.out.println("There are no overdue unpaid installments.");return;}
        System.out.printf("%-8s %-8s %-12s %-14s %-14s %-10s%n","Inst.ID","Loan ID","Due Date","Amount","Paid","Status");
        for(Installment x:rows) System.out.printf("%-8d %-8d %-12s %-14s %-14s %-10s%n",
            x.getId(),x.getLoanId(),x.getDueDate(),MoneyUtil.format(x.getTotalAmount()),
            MoneyUtil.format(x.getPaidAmount()),x.getStatus());
    }
    private void summary() throws SQLException {
        int id=readInt("Enter loan ID: "); Map<String,Double> data=reportingService.getSummary(id);
        System.out.println("\n--- Loan Summary (ID: "+id+") ---");
        data.forEach((k,v)->System.out.println(k+": "+("Installments paid".equals(k)?v.intValue():MoneyUtil.format(v))));
    }
    private void export() throws Exception {
        int id=readInt("Enter loan ID to export: ");
        Path file=CsvExporter.exportSchedule(id,scheduleService.getSchedule(id));
        System.out.println("CSV exported: "+file.toAbsolutePath());
    }
    private void printSchedule(List<Installment> rows){
        if(rows.isEmpty()){System.out.println("No installments found.");return;}
        System.out.printf("%-5s %-12s %-12s %-12s %-12s %-12s %-12s %-9s %-12s%n",
            "ID","Due Date","Principal","Interest","EMI","Paid","Remaining","Status","Balance");
        for(Installment x:rows) System.out.printf("%-5d %-12s %-12s %-12s %-12s %-12s %-12s %-9s %-12s%n",
            x.getId(),x.getDueDate(),MoneyUtil.format(x.getPrincipalComponent()),
            MoneyUtil.format(x.getInterestComponent()),MoneyUtil.format(x.getTotalAmount()),
            MoneyUtil.format(x.getPaidAmount()),MoneyUtil.format(MoneyUtil.round(x.getTotalAmount()-x.getPaidAmount())),
            x.getStatus(),MoneyUtil.format(x.getOutstandingAfter()));
    }
    private String prompt(String message){System.out.print(message);return in.nextLine().trim();}
    private double readDouble(String message){
        while(true){try{return Double.parseDouble(prompt(message));}
            catch(NumberFormatException e){System.out.println("Please enter a valid number.");}}
    }
    private int readInt(String message){
        while(true){try{return Integer.parseInt(prompt(message));}
            catch(NumberFormatException e){System.out.println("Please enter a whole number.");}}
    }
    private LocalDate readDate(String message){
        while(true){try{return LocalDate.parse(prompt(message));}
            catch(DateTimeParseException e){System.out.println("Use YYYY-MM-DD format.");}}
    }
    private String shorten(String s,int max){return s.length()<=max?s:s.substring(0,max-1)+"…";}
}
