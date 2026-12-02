package com.navdeep.loanplanner.model;

import java.time.LocalDate;

public class Installment {
    private int id;
    private final int loanId, installmentNo;
    private final LocalDate dueDate, paymentDate;
    private final double principalComponent, interestComponent, totalAmount, paidAmount, outstandingAfter;
    private final String status;

    public Installment(int id, int loanId, int installmentNo, LocalDate dueDate,
            double principalComponent, double interestComponent, double totalAmount,
            double paidAmount, LocalDate paymentDate, double outstandingAfter, String status) {
        this.id=id; this.loanId=loanId; this.installmentNo=installmentNo; this.dueDate=dueDate;
        this.principalComponent=principalComponent; this.interestComponent=interestComponent;
        this.totalAmount=totalAmount; this.paidAmount=paidAmount; this.paymentDate=paymentDate;
        this.outstandingAfter=outstandingAfter; this.status=status;
    }
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public int getLoanId(){return loanId;} public int getInstallmentNo(){return installmentNo;}
    public LocalDate getDueDate(){return dueDate;}
    public double getPrincipalComponent(){return principalComponent;}
    public double getInterestComponent(){return interestComponent;}
    public double getTotalAmount(){return totalAmount;} public double getPaidAmount(){return paidAmount;}
    public LocalDate getPaymentDate(){return paymentDate;}
    public double getOutstandingAfter(){return outstandingAfter;} public String getStatus(){return status;}
}
