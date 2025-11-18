package ChatBot_QuestionValidation;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.RollingFileAppender;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class QA_001 {
	

	WebDriver driver;

	public String getPropertyFileValue(String key) throws FileNotFoundException, IOException {
		Properties properties = new Properties();
		properties.load(new FileInputStream(System.getProperty("user.dir") + "\\Chatbot_input.properties"));
		Object object = properties.get(key);
		String value = (String) object;
		return value;

	}

	@BeforeTest
	public void browseropen() throws FileNotFoundException, IOException {
		driver = new ChromeDriver();
		driver.manage().window().maximize();
		driver.manage().deleteAllCookies();
		String url=getPropertyFileValue("url");
		driver.get(url);
		logger.info("URL Entered");
		System.out.println("URL Entered");

	}

	@Test(priority = 1, dataProvider = "referenceData")
	public void QA_Validation(String question, String expectedAnswer) throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
		
//		driver.findElement(By.xpath("")).click();/////////////////////////////////////////
//		System.out.println("ChatBot Icon clicked");
//		logger.info("ChatBot Icon Clicked");
		Thread.sleep(1500);
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[text()='Send']")));///////////////////
			WebElement questionField = driver.findElement(By.xpath(""));//////////////////////////////
			questionField.sendKeys(question);
			System.out.println("Question Entered");
			logger.info("Question Entered");
			driver.findElement(By.xpath("//button[text()='Send']")).click();
			System.out.println("Send Button Clicked");
			logger.info("Send Button Clicked");
			System.out.println("Question Field Entered - " + question);
			logger.info("Question Field Entered - " + question);
		} catch (Exception e) {
			System.out.println("Question Field Not Found");
			logger.info("Question Field Not Found");
			Assert.fail();
		}

		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("")));///////////////////
			WebElement answerField = driver.findElement(By.xpath(""));//////////////////////////////
			String actualAnswer = answerField.getText();
			if (actualAnswer.equals(expectedAnswer)) {
				System.out.println("Question and Answer are matched");
				logger.info("Question and Answer are matched");
			} else {
				System.out.println("Q A are Not matched - " + actualAnswer);
				logger.info("Q A are Not matched - " + actualAnswer);
				Assert.fail();
			}

		} catch (Exception e) {
			System.out.println("Answer Response is too late for the question - " + question);
			logger.info("Answer Response is too late for the question - " + question);
			Assert.fail();
		}

	}
	
	// @AfterTest
	public void closebrowser() {

		if (driver != null) {
			try {
				driver.quit(); // Properly close session
			} catch (WebDriverException e) {
				System.err.println("WebDriverException caught during quit(): " + e.getMessage());
				// You can log or handle Connection Reset specifically
				if (e.getMessage().contains("Connection reset")) {
					// handle or log specifically
				}
			} catch (Exception e) {
				System.err.println("Unexpected error during driver quit: " + e.getMessage());
			}
		}
	}

	// ----------------------------------------------Data Provider Code--------------------------------------------------------------------
	@DataProvider(name = "referenceData")
	public Object[][] getDataFromExcel() throws FileNotFoundException, IOException {
		String filePath = System.getProperty("user.dir") + "Reference Question.xlsx";
		String sheetName = "Sheet1";
		return readExcelData(filePath, sheetName);
	}

	private Object[][] readExcelData(String filePath, String sheetName) {
		List<Object[]> dataList = new ArrayList();

		try (FileInputStream fis = new FileInputStream(new File(filePath));
				Workbook workbook = WorkbookFactory.create(fis)) {

			Sheet sheet = workbook.getSheet(sheetName);
			Iterator<Row> rows = sheet.iterator();

			while (rows.hasNext()) {
				Row row = rows.next();
				List<String> cellList = new ArrayList<>();

				boolean skipRow = false;

				for (Cell cell : row) {
					cell.setCellType(CellType.STRING);
					String value = cell.getStringCellValue().trim();

					if (value.isEmpty()) {
						skipRow = true; // Skip if any cell in the row is empty
						break;
					}

					cellList.add(value);
				}

				if (!skipRow && !cellList.isEmpty()) {
					dataList.add(cellList.toArray(new Object[0]));
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return dataList.toArray(new Object[0][]);
	}
		
	
	
//----------------------------------------------------------------Log File Appender -------------------------------------------------------
	public static Logger logger = Logger.getLogger(QA_001.class);
	static {
		String stamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm").format(new Date());
		String logFileName = "logs/" + stamp + "-Company filter Log.log";

		try {
			RollingFileAppender rollingFileAppender = new RollingFileAppender();
			rollingFileAppender.setName("FileLogger");
			rollingFileAppender.setFile(logFileName);
			rollingFileAppender.setMaxFileSize("5MB");
			rollingFileAppender.setMaxBackupIndex(10);
			rollingFileAppender.setLayout(new PatternLayout("%d{ISO8601} %-5p %c{1} - %m%n"));
			rollingFileAppender.activateOptions();
			logger.addAppender(rollingFileAppender);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
