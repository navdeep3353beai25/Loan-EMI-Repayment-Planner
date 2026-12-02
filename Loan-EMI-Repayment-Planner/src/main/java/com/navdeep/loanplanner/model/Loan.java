package com.navdeep.loanplanner.model;

import java.time.LocalDate;

public class Loan {
    private int id;
    private final String borrowerName;
    private final double principal, annualInterestRate, emi;
    private final int tenureMonths;
    private final LocalDate startDate;

    public Loan(int id, String borrowerName, double principal, double annualInterestRate,
                int tenureMonths, LocalDate startDate, double emi) {
        this.id=id; this.borrowerName=borrowerName; this.principal=principal;
        this.annualInterestRate=annualInterestRate; this.tenureMonths=tenureMonths;
        this.startDate=startDate; this.emi=emi;
    }
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public String getBorrowerName(){return borrowerName;}
    public double getPrincipal(){return principal;}
    public double getAnnualInterestRate(){return annualInterestRate;}
    public int getTenureMonths(){return tenureMonths;}
    public LocalDate getStartDate(){return startDate;}
    public double getEmi(){return emi;}
}
