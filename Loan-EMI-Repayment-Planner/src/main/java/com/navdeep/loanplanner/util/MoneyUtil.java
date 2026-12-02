package com.navdeep.loanplanner.util;
public final class MoneyUtil {
    private MoneyUtil() {}
    public static double round(double v){return Math.round((v+1e-9)*100.0)/100.0;}
    public static String format(double v){return String.format("₹%,.2f",v);}
}
