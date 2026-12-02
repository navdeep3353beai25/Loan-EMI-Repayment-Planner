package com.navdeep.loanplanner.util;
public final class LoanCalculator {
    private LoanCalculator() {}
    public static double monthlyRate(double annualPercent){return annualPercent/1200.0;}
    public static double calculateEmi(double principal,double annualPercent,int months){
        if(principal<=0 || months<=0) throw new IllegalArgumentException("Principal and tenure must be positive.");
        double r=monthlyRate(annualPercent);
        if(r==0) return MoneyUtil.round(principal/months);
        double power=Math.pow(1+r,months);
        return MoneyUtil.round(principal*r*power/(power-1));
    }
}
