package com.navdeep.loanplanner.service;

import com.navdeep.loanplanner.model.*;
import com.navdeep.loanplanner.repository.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class ReportingService {
    private final LoanRepository loans;
    private final InstallmentRepository installments;
    public ReportingService(LoanRepository loans,InstallmentRepository installments){
        this.loans=loans; this.installments=installments;
    }
    public Map<String,Double> getSummary(int loanId) throws SQLException {
        List<Installment> rows=installments.findByLoanId(loanId);
        if(rows.isEmpty() && loans.findById(loanId).isEmpty()) throw new IllegalArgumentException("Loan ID not found.");
        double interest=rows.stream().mapToDouble(Installment::getInterestComponent).sum();
        double paid=rows.stream().mapToDouble(Installment::getPaidAmount).sum();
        double scheduled=rows.stream().mapToDouble(Installment::getTotalAmount).sum();
        long paidCount=rows.stream().filter(x->"PAID".equals(x.getStatus())).count();
        Map<String,Double> result=new LinkedHashMap<>();
        result.put("Total interest",interest); result.put("Total scheduled",scheduled);
        result.put("Amount paid",paid); result.put("Amount remaining",Math.max(0,scheduled-paid));
        result.put("Installments paid",(double)paidCount); return result;
    }
    public List<Installment> getOverdue() throws SQLException{return installments.findOverdue(LocalDate.now());}
    public List<Loan> getLoansSortedByBorrower() throws SQLException {
        return loans.findAll().stream().sorted(Comparator.comparing(Loan::getBorrowerName,String.CASE_INSENSITIVE_ORDER)).toList();
    }
}
