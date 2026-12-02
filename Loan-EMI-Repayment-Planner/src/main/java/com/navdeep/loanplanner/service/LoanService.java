package com.navdeep.loanplanner.service;

import com.navdeep.loanplanner.model.Loan;
import com.navdeep.loanplanner.repository.LoanRepository;
import com.navdeep.loanplanner.util.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class LoanService {
    private final LoanRepository repository;
    public LoanService(LoanRepository repository){this.repository=repository;}
    public Loan register(String name,double principal,double rate,int months,LocalDate start) throws SQLException {
        InputValidator.validateLoan(name,principal,rate,months,start);
        Loan loan=new Loan(0,name.trim(),principal,rate,months,start,
            LoanCalculator.calculateEmi(principal,rate,months));
        loan.setId(repository.save(loan)); return loan;
    }
    public List<Loan> getAllLoans() throws SQLException{return repository.findAll();}
    public Optional<Loan> getLoan(int id) throws SQLException{return repository.findById(id);}
}
