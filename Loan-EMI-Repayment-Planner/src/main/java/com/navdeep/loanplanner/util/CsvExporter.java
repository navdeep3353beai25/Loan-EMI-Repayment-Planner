package com.navdeep.loanplanner.util;

import com.navdeep.loanplanner.model.Installment;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public final class CsvExporter {
    private CsvExporter(){}
    public static Path exportSchedule(int loanId,List<Installment> rows) throws IOException {
        Path dir=Path.of("exports"); Files.createDirectories(dir);
        Path file=dir.resolve("loan_"+loanId+"_schedule.csv");
        try(BufferedWriter w=Files.newBufferedWriter(file,StandardCharsets.UTF_8)){
            w.write("Installment No,Due Date,Principal,Interest,EMI,Paid,Remaining,Status,Outstanding After"); w.newLine();
            for(Installment x:rows){
                w.write(x.getInstallmentNo()+","+x.getDueDate()+","+x.getPrincipalComponent()+","+
                    x.getInterestComponent()+","+x.getTotalAmount()+","+x.getPaidAmount()+","+
                    MoneyUtil.round(x.getTotalAmount()-x.getPaidAmount())+","+x.getStatus()+","+x.getOutstandingAfter());
                w.newLine();
            }
        }
        return file;
    }
}
