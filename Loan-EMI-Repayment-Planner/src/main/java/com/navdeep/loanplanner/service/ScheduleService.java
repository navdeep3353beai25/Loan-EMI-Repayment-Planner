package com.navdeep.loanplanner.service;

import com.navdeep.loanplanner.model.*;
import com.navdeep.loanplanner.repository.*;
import com.navdeep.loanplanner.util.MoneyUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class ScheduleService {
    private final LoanRepository loans;
    private final InstallmentRepository installments;
    public ScheduleService(LoanRepository loans,InstallmentRepository installments){
        this.loans=loans; this.installments=installments;
    }
    public List<Installment> createSchedule(Loan loan) throws SQLException {
        List<Installment> rows=new ArrayList<>();
        double balance=loan.getPrincipal(), rate=loan.getAnnualInterestRate()/1200.0;
        for(int month=1;month<=loan.getTenureMonths();month++){
            double interest=MoneyUtil.round(balance*rate);
            double principal=MoneyUtil.round(loan.getEmi()-interest);
            if(month==loan.getTenureMonths() || principal>balance) principal=MoneyUtil.round(balance);
            principal=Math.min(principal,balance);
            double closing=MoneyUtil.round(Math.max(0,balance-principal));
            double total=MoneyUtil.round(principal+interest);
            rows.add(new Installment(0,loan.getId(),month,loan.getStartDate().plusMonths(month),
                principal,interest,total,0,null,closing,"PENDING"));
            balance=closing;
        }
        installments.saveAll(rows); return rows;
    }
    public List<Installment> getSchedule(int loanId) throws SQLException {
        if(loans.findById(loanId).isEmpty()) throw new IllegalArgumentException("Loan ID not found.");
        return installments.findByLoanId(loanId);
    }
}
