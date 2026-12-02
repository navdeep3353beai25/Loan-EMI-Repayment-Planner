package com.navdeep.loanplanner.repository;

import com.navdeep.loanplanner.db.DatabaseManager;
import com.navdeep.loanplanner.model.Installment;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class InstallmentRepository {
    public void saveAll(List<Installment> rows) throws SQLException {
        String sql="INSERT INTO installments(loan_id,installment_no,due_date,principal_component,interest_component,total_amount,paid_amount,outstanding_after,status) VALUES(?,?,?,?,?,?,?,?,?)";
        try(Connection c=DatabaseManager.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            for(Installment x:rows){
                p.setInt(1,x.getLoanId()); p.setInt(2,x.getInstallmentNo()); p.setString(3,x.getDueDate().toString());
                p.setDouble(4,x.getPrincipalComponent()); p.setDouble(5,x.getInterestComponent());
                p.setDouble(6,x.getTotalAmount()); p.setDouble(7,x.getPaidAmount());
                p.setDouble(8,x.getOutstandingAfter()); p.setString(9,x.getStatus()); p.addBatch();
            }
            p.executeBatch();
        }
    }
    public List<Installment> findByLoanId(int loanId) throws SQLException {
        List<Installment> rows=new ArrayList<>();
        try(Connection c=DatabaseManager.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT * FROM installments WHERE loan_id=? ORDER BY installment_no")){
            p.setInt(1,loanId); try(ResultSet r=p.executeQuery()){while(r.next()) rows.add(map(r));}
        }
        return rows;
    }
    public Optional<Installment> findById(int id) throws SQLException {
        try(Connection c=DatabaseManager.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM installments WHERE id=?")){
            p.setInt(1,id); try(ResultSet r=p.executeQuery()){if(r.next()) return Optional.of(map(r));}
        }
        return Optional.empty();
    }
    public void recordPayment(int id,double amount,LocalDate date,String note) throws SQLException {
        try(Connection c=DatabaseManager.getConnection()){
            c.setAutoCommit(false);
            try{
                double total,paid; String status;
                try(PreparedStatement p=c.prepareStatement("SELECT total_amount,paid_amount,status FROM installments WHERE id=?")){
                    p.setInt(1,id); try(ResultSet r=p.executeQuery()){
                        if(!r.next()) throw new SQLException("Installment ID not found.");
                        total=r.getDouble(1); paid=r.getDouble(2); status=r.getString(3);
                    }
                }
                double remaining=Math.round((total-paid)*100.0)/100.0;
                if("PAID".equals(status) || amount>remaining+0.009)
                    throw new IllegalArgumentException("Payment exceeds the installment's remaining amount.");
                double updated=Math.round((paid+amount)*100.0)/100.0;
                String newStatus=updated>=total-0.009?"PAID":"PARTIAL";
                try(PreparedStatement p=c.prepareStatement("INSERT INTO payments(installment_id,amount,payment_date,note) VALUES(?,?,?,?)")){
                    p.setInt(1,id); p.setDouble(2,amount); p.setString(3,date.toString()); p.setString(4,note==null?"":note); p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("UPDATE installments SET paid_amount=?,payment_date=?,status=? WHERE id=?")){
                    p.setDouble(1,updated); p.setString(2,date.toString()); p.setString(3,newStatus); p.setInt(4,id); p.executeUpdate();
                }
                c.commit();
            }catch(Exception e){
                c.rollback();
                if(e instanceof SQLException se) throw se;
                if(e instanceof RuntimeException re) throw re;
                throw new SQLException(e);
            }finally{c.setAutoCommit(true);}
        }
    }
    public List<Installment> findOverdue(LocalDate today) throws SQLException {
        List<Installment> rows=new ArrayList<>();
        try(Connection c=DatabaseManager.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT * FROM installments WHERE due_date < ? AND status <> 'PAID' ORDER BY due_date")){
            p.setString(1,today.toString()); try(ResultSet r=p.executeQuery()){while(r.next()) rows.add(map(r));}
        }
        return rows;
    }
    private Installment map(ResultSet r) throws SQLException {
        String pd=r.getString("payment_date");
        return new Installment(r.getInt("id"),r.getInt("loan_id"),r.getInt("installment_no"),
            LocalDate.parse(r.getString("due_date")),r.getDouble("principal_component"),
            r.getDouble("interest_component"),r.getDouble("total_amount"),r.getDouble("paid_amount"),
            pd==null?null:LocalDate.parse(pd),r.getDouble("outstanding_after"),r.getString("status"));
    }
}
