package ChatBot_QuestionValidation;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.annotations.Test;



public class Demo {
	  	@Test
	    public void transformRawExcelData() throws IOException {
	        String rawFilePath = "C:\\Users\\Ram prathees\\eclipse-workspace\\DCI.ChatBot_Automation\\Reference Question.xlsx";           // Input file with 1 column
	        String outputFilePath = "C:\\Users\\Ram prathees\\eclipse-workspace\\DCI.ChatBot_Automation\\new sheet.xlsx"; // Output file with 2 columns per row

	        // Open raw file
	        FileInputStream fis = new FileInputStream(rawFilePath);
	        XSSFWorkbook rawWorkbook = new XSSFWorkbook(fis);
	        XSSFSheet rawSheet = rawWorkbook.getSheetAt(0);

	        // Create new workbook
	        XSSFWorkbook newWorkbook = new XSSFWorkbook();
	        XSSFSheet newSheet = newWorkbook.createSheet("Transformed");

	        int rowCount = rawSheet.getLastRowNum();
	        int newRowIdx = 0;

	        for (int i = 0; i <= rowCount; i += 2) {
	            Row newRow = newSheet.createRow(newRowIdx++);

	            // Read two rows at a time from raw sheet
	            String firstValue = getCellValue(rawSheet, i);
	            String secondValue = getCellValue(rawSheet, i + 1);

	            newRow.createCell(0).setCellValue(firstValue);
	            newRow.createCell(1).setCellValue(secondValue);
	        }

	        // Write new Excel file
	        FileOutputStream fos = new FileOutputStream(outputFilePath);
	        newWorkbook.write(fos);

	        // Close resources
	        fos.close();
	        rawWorkbook.close();
	        newWorkbook.close();

	        System.out.println("Transformation completed. Output saved to: " + outputFilePath);
	    }

	    private String getCellValue(Sheet sheet, int rowIndex) {
	        if (rowIndex > sheet.getLastRowNum()) {
	            return ""; // Avoid ArrayIndexOutOfBounds
	        }

	        Row row = sheet.getRow(rowIndex);
	        if (row == null || row.getCell(0) == null) {
	            return "";
	        }

	        Cell cell = row.getCell(0);
	        cell.setCellType(CellType.STRING); // Force as String
	        return cell.getStringCellValue().trim();
	    }
}
