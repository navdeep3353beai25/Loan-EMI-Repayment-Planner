package com.navdeep.loanplanner.util;

import java.time.LocalDate;

public final class InputValidator {
    private InputValidator() {}
    public static void validateLoan(String name,double principal,double rate,int months,LocalDate date){
        if(name==null || name.isBlank()) throw new IllegalArgumentException("Borrower name is required.");
        if(!Double.isFinite(principal) || principal<=0) throw new IllegalArgumentException("Principal must be positive.");
        if(!Double.isFinite(rate) || rate<0 || rate>100) throw new IllegalArgumentException("Rate must be between 0 and 100.");
        if(months<=0 || months>600) throw new IllegalArgumentException("Tenure must be between 1 and 600 months.");
        if(date==null) throw new IllegalArgumentException("Start date is required.");
    }
    public static void validatePayment(double amount){
        if(!Double.isFinite(amount) || amount<=0) throw new IllegalArgumentException("Payment must be positive.");
    }
}
