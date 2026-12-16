package com.em.serviceimpl;

import com.em.entity.Transaction;
import com.em.repository.TransactionRepository;
import com.em.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public String uploadExcel(MultipartFile file) {
        try{
        Workbook workbook= WorkbookFactory.create(file.getInputStream());
        Sheet sheet=workbook.getSheetAt(0);

            List<Object[]> batchArgs=new ArrayList<>();
            String sql="INSERT INTO transactions(transaction_id,account_number,customer_name,amount,transaction_type,transaction_date) VALUES (?,?,?,?,?,?)";
            DataFormatter formatter = new DataFormatter();
            for(int i=1;i<sheet.getLastRowNum();i++){

                Row row = sheet.getRow(i);

                batchArgs.add(new Object[]{
                        formatter.formatCellValue(row.getCell(0)),
                        formatter.formatCellValue(row.getCell(1)),
                        formatter.formatCellValue(row.getCell(2)),
                        Double.parseDouble(formatter.formatCellValue(row.getCell(3))),                        formatter.formatCellValue(row.getCell(4)),
                        formatter.formatCellValue(row.getCell(5))
                });
                if(batchArgs.size()==1000){
                    jdbcTemplate.batchUpdate(sql,batchArgs);
                    batchArgs.clear();
                }
            }
            if(!batchArgs.isEmpty()){
                jdbcTemplate.batchUpdate(sql,batchArgs);
            }
            workbook.close();
        return "2,00,000 Records Imported Successfully!";

        }
        catch (Exception e){
        throw new RuntimeException(e.getMessage());}
    }



    @Override
    public ByteArrayResource downloadExcel() {
        try{
            List<Transaction> transactions=transactionRepository.findAll();
            Workbook workbook=new XSSFWorkbook();
            Sheet sheet=workbook.createSheet("Transactions");
            Row header=sheet.createRow(0);

            header.createCell(0).setCellValue("Transaction ID");
            header.createCell(1).setCellValue("Account Number");
            header.createCell(2).setCellValue("Customer Name");
            header.createCell(3).setCellValue("Amount");
            header.createCell(4).setCellValue("Transaction Type");
            header.createCell(5).setCellValue("Transaction Date");

            int rowNum=1;
            for(Transaction transaction:transactions){
                Row row=sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(transaction.getTransactionId());
                row.createCell(1).setCellValue(transaction.getAccountNumber());
                row.createCell(2).setCellValue(transaction.getCustomerName());
                row.createCell(3).setCellValue(transaction.getAmount());
                row.createCell(4).setCellValue(transaction.getTransactionType());
                row.createCell(5).setCellValue(transaction.getTransactionDate());
            }
            ByteArrayOutputStream outputStream=new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
        return new ByteArrayResource(outputStream.toByteArray());
    }
        catch (Exception e){
        throw new RuntimeException(e.getMessage());}
    }
}
