package com.navdeep.loanplanner.repository;

import com.navdeep.loanplanner.db.DatabaseManager;
import com.navdeep.loanplanner.model.Loan;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class LoanRepository {
    public int save(Loan loan) throws SQLException {
        String sql="INSERT INTO loans(borrower,principal,annual_rate,tenure_months,start_date,emi) VALUES(?,?,?,?,?,?)";
        try(Connection c=DatabaseManager.getConnection();
            PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            p.setString(1,loan.getBorrowerName()); p.setDouble(2,loan.getPrincipal());
            p.setDouble(3,loan.getAnnualInterestRate()); p.setInt(4,loan.getTenureMonths());
            p.setString(5,loan.getStartDate().toString()); p.setDouble(6,loan.getEmi()); p.executeUpdate();
            try(ResultSet k=p.getGeneratedKeys()){if(k.next()) return k.getInt(1);}
        }
        throw new SQLException("Could not retrieve generated loan ID.");
    }
    public List<Loan> findAll() throws SQLException {
        List<Loan> result=new ArrayList<>();
        try(Connection c=DatabaseManager.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT * FROM loans ORDER BY id DESC");
            ResultSet r=p.executeQuery()){while(r.next()) result.add(map(r));}
        return result;
    }
    public Optional<Loan> findById(int id) throws SQLException {
        try(Connection c=DatabaseManager.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT * FROM loans WHERE id=?")){
            p.setInt(1,id); try(ResultSet r=p.executeQuery()){if(r.next()) return Optional.of(map(r));}
        }
        return Optional.empty();
    }
    private Loan map(ResultSet r) throws SQLException {
        return new Loan(r.getInt("id"),r.getString("borrower"),r.getDouble("principal"),
            r.getDouble("annual_rate"),r.getInt("tenure_months"),
            LocalDate.parse(r.getString("start_date")),r.getDouble("emi"));
    }
}
