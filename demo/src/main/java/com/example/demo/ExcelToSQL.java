package com.example.demo;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Iterator;

public class ExcelToSQL {
    public static void main(String[] args) {
        String excelFilePath = "C:\\Users\\DELL\\Downloads\\accounts.xlsx";
        String tableName = "restrcition";  // Replace with your actual table name

        try (FileInputStream fis = new FileInputStream(excelFilePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                Cell cell = row.getCell(0); // Assuming single column

                if (cell != null) {
                    String value = "";

                    // Handle numeric cells
                    if (cell.getCellType() == CellType.NUMERIC) {
                        // Format to preserve leading zeros if needed
                        long numericValue = (long) cell.getNumericCellValue();
                        value = String.format("%09d", numericValue); // Pad to 9 digits
                    }

                    // Handle string cells too, just in case
                    else if (cell.getCellType() == CellType.STRING) {
                        value = cell.getStringCellValue().trim();
                    }

                    if (value.length() == 9) {
                        String column1 = value.substring(0, 3);
                        String column2 = value.substring(3, 9);

                        String sql = String.format(
                                "INSERT INTO %s VALUES ('%s', '%s');",
                                tableName, column1, column2
                        );

                        System.out.println(sql);
                    } else {
                        System.out.println("Invalid value at row " + row.getRowNum() + ": " + value);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
