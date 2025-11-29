//package com.crackit.springbatch.demo.config;
//
//import com.crackit.springbatch.demo.entity.Employee;
//import com.crackit.springbatch.demo.repository.EmployeeRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.batch.item.Chunk;
//import org.springframework.batch.item.ItemWriter;
//
//@RequiredArgsConstructor
//public class EmployeeWriter implements ItemWriter<Employee> {
//    private final EmployeeRepository employeeRepository;
//
//
//    @Override
//    public void write(Chunk<? extends Employee> chunk) throws Exception {
//        employeeRepository.saveAll(chunk);
//    }
//}




//
//package com.crackit.springbatch.demo.config;
//
//import com.crackit.springbatch.demo.dto.EmployeeDto;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.batch.item.Chunk;
//import org.springframework.batch.item.ExecutionContext;
//import org.springframework.batch.item.ItemStreamWriter;
//
//import java.io.FileOutputStream;
//import java.io.IOException;
//
//public class EmployeeExcelWriter implements ItemStreamWriter<EmployeeDto> {
//
//    private final String filePath;
//    private Workbook workbook;
//    private Sheet sheet;
//    private int currentRow = 0;
//
//    public EmployeeExcelWriter(String filePath) {
//        this.filePath = filePath;
//    }
//
//    @Override
//    public void open(ExecutionContext executionContext) {
//        workbook = new XSSFWorkbook();
//        sheet = workbook.createSheet("Employees");
//        createHeaderRow();
//    }
//
//    private void createHeaderRow() {
//        Row row = sheet.createRow(currentRow++);
//        String[] headers = {"ID", "Full Name", "Job Title", "Department", "Business Unit", "Gender", "Ethnicity", "Age"};
//
//        for (int i = 0; i < headers.length; i++) {
//            Cell cell = row.createCell(i);
//            cell.setCellValue(headers[i]);
//        }
//    }
//
//    @Override
//    public void write(Chunk<? extends EmployeeDto> chunk) {
//        for (EmployeeDto emp : chunk) {
//            Row row = sheet.createRow(currentRow++);
//            row.createCell(0).setCellValue(emp.employeeId());
//            row.createCell(1).setCellValue(emp.fullName());
//            row.createCell(2).setCellValue(emp.jobTitle());
//            row.createCell(3).setCellValue(emp.department());
//            row.createCell(4).setCellValue(emp.businessUnit());
//            row.createCell(5).setCellValue(emp.gender());
//            row.createCell(6).setCellValue(emp.ethnicity());
//            row.createCell(7).setCellValue(emp.age() != null ? emp.age() : 0);
//        }
//    }
//
//    @Override
//    public void close() {
//        // 1. If workbook is null, it means we already closed it. Return to prevent errors.
//        if (workbook == null) {
//            return;
//        }
//
//        try (FileOutputStream fos = new FileOutputStream(filePath)) {
//            workbook.write(fos);
//        } catch (IOException e) {
//            throw new RuntimeException("Error writing Excel file", e);
//        } finally {
//            try {
//                workbook.close();
//            } catch (IOException e) {
//                // log warning if needed
//            }
//            // 2. Critical: Set to null to ensure this block doesn't run twice
//            this.workbook = null;
//        }
//    }
//
//    @Override
//    public void update(ExecutionContext executionContext) {}
//}


package com.crackit.springbatch.demo.config;

import com.crackit.springbatch.demo.dto.EmployeeDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamWriter;

import java.io.FileOutputStream;
import java.io.IOException;

public class EmployeeExcelWriter implements ItemStreamWriter<EmployeeDto> {

    private final String filePath;
    private Workbook workbook;
    private Sheet sheet;
    private int currentRow = 0;

    public EmployeeExcelWriter(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void open(ExecutionContext executionContext) {
        System.out.println("DEBUG: Opening Excel Writer...");
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Employees");
        createHeaderRow();
        System.out.println("DEBUG: Workbook created and Headers added.");
    }

    private void createHeaderRow() {
        Row row = sheet.createRow(currentRow++);
        String[] headers = {"ID", "Full Name", "Job Title", "Department", "Business Unit", "Gender", "Ethnicity", "Age"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(headers[i]);
        }
    }

    @Override
    public void write(Chunk<? extends EmployeeDto> chunk) {
        // LOGGING: This will tell us if data is actually coming from the DB
        System.out.println("DEBUG: WRITING CHUNK. Size = " + chunk.size());

        for (EmployeeDto emp : chunk) {
            Row row = sheet.createRow(currentRow++);
            row.createCell(0).setCellValue(emp.employeeId());
            row.createCell(1).setCellValue(emp.fullName());
            row.createCell(2).setCellValue(emp.jobTitle());
            row.createCell(3).setCellValue(emp.department());
            row.createCell(4).setCellValue(emp.businessUnit());
            row.createCell(5).setCellValue(emp.gender());
            row.createCell(6).setCellValue(emp.ethnicity());
            row.createCell(7).setCellValue(emp.age() != null ? emp.age() : 0);
        }
    }

    @Override
    public void close() {
        // 1. Safety Check: If workbook is null, we already closed it. Do nothing.
        if (workbook == null) {
            return;
        }

        System.out.println("DEBUG: Closing Writer...");

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            System.out.println("DEBUG: Attempting to write to file: " + filePath);
            workbook.write(fos);
            System.out.println("DEBUG: SUCCESS! File written.");
        } catch (IOException e) {
            System.err.println("DEBUG: ERROR writing file.");
            throw new RuntimeException("Error writing Excel file", e);
        } finally {
            try {
                // 2. Close the workbook to free memory
                workbook.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            // 3. CRITICAL FIX: Set workbook to null so the second call skips the logic
            this.workbook = null;
        }
    }

    @Override
    public void update(ExecutionContext executionContext) {}
}