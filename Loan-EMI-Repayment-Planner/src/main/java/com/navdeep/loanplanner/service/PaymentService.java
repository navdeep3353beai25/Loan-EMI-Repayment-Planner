package com.navdeep.loanplanner.service;

import com.navdeep.loanplanner.repository.InstallmentRepository;
import com.navdeep.loanplanner.util.InputValidator;
import java.sql.SQLException;
import java.time.LocalDate;

public class PaymentService {
    private final InstallmentRepository repository;
    public PaymentService(InstallmentRepository repository){this.repository=repository;}
    public void pay(int installmentId,double amount,String note) throws SQLException {
        InputValidator.validatePayment(amount);
        repository.recordPayment(installmentId,amount,LocalDate.now(),note);
    }
}
