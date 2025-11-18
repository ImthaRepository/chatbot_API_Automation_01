package API_Automation;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.RollingFileAppender;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.File;
import org.jsoup.nodes.Element;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class Final_2_links_integration {
	
	String baseURI = "http://65.0.250.241:5010/chat";
	String filename = "teen301-351";
	String linkfilename = "teenlink";
	int startIndex = 0; // inclusive
	int endIndex = 1; // exclusive
	
	private static final String UNWANTED_SUFFIX = "Would you like more resources? Yes No";

	@DataProvider(name = "formDataProvider")
	public Iterator<Object[]> getFormData() throws Exception {
		// Define start and end index (you can make these configurable)

		JSONParser parser = new JSONParser();
		Object obj = parser.parse(new FileReader(System.getProperty("user.dir") + "\\knowledge base\\"+filename+".json"));
		org.json.simple.JSONArray dataArray = (org.json.simple.JSONArray) obj;

		// Ensure bounds are valid
		if (startIndex < 0)
			startIndex = 0;
		if (endIndex > dataArray.size())
			endIndex = dataArray.size();
		if (startIndex >= endIndex) {
			throw new IllegalArgumentException("Invalid range: startIndex >= endIndex");
		}

		// Extract subset of JSON objects
		List<Object[]> subset = new ArrayList<>();
		for (int i = startIndex; i <= endIndex; i++) {
			subset.add(new Object[] { dataArray.get(i) });
		}

		return subset.iterator();
	}

	@Test(dataProvider = "formDataProvider")
	public void testFormDataAPI(Object data) throws Exception {
		JSONObject jsonData = (JSONObject) data;

		// Send API request
		Response response = RestAssured.given().baseUri(baseURI) // Replace with your endpoint
				.formParam("message", jsonData.get("question")).post();

		//System.out.println("Raw Response: " + response.prettyPrint());

		// Parse response JSON
		JSONObject responseJson;
		try {
			JSONParser parser = new JSONParser();
			responseJson = (JSONObject) parser.parse(response.getBody().asString());
		} catch (Exception e) {
			throw new AssertionError("Response is not valid JSON: " + e.getMessage());
		}

		// Clean and compare each field
		compareField("response", "answer", responseJson, jsonData, jsonData.get("id").toString(),
				jsonData.get("question").toString());

		// System.out.println("✅ Test passed for user: " + jsonData.get("question"));
	}

	private void compareField(String field, String res, JSONObject responseJson, JSONObject inputJson,
			String questionid, String question) throws Exception {
		if (!responseJson.containsKey(field)) {
			throw new AssertionError("❌ Response missing field: " + field);
		}

		String rawValue = responseJson.get(field).toString();
		//System.out.println("Raw Value: " + rawValue);

		// Remove HTML tags
		String cleanText = Jsoup.parse(rawValue).text().trim();
		//System.out.println("Cleaned Text: " + cleanText);

		// Remove unwanted trailing static text (if present)
		if (cleanText.endsWith(UNWANTED_SUFFIX)) {
			cleanText = cleanText.substring(0, cleanText.length() - UNWANTED_SUFFIX.length()).trim();
			//System.out.println("Trimmed Unwanted Suffix: " + cleanText);
		}

		String expectedText = inputJson.get(res).toString().trim();
		contentcheck(inputJson.get(res).toString().trim(), cleanText);

		// Normalize both strings before comparison:
		// 1. Convert to lowercase (ignore case)
		// 2. Remove single and double quotes (ignore punctuation)

		String normalizedActual = cleanText.toLowerCase().replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") 
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();
		
		
		// Remove quotes and punctuation marks
		String normalizedExpected = expectedText.toLowerCase().replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") 
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();

		System.out.println("Normalized Actual: " + normalizedActual);
		System.out.println("Normalized Expect: " + normalizedExpected);

		// Compare normalized versions
		if (normalizedActual.equals(normalizedExpected)) {
			compareLinks(rawValue , questionid);
			info("✅ Match in field  - " + questionid + " - " + question);

		} else {
			info("❌ Mismatch in field - " + questionid + " - " + question);
			Assert.assertEquals(normalizedActual, normalizedExpected);
		}

	}

	
	public void contentcheck(String expectdata, String response) {


		// Split both contents by spaces to compare word by word
		// Remove quotes and punctuation marks

		String normalizedActual = response.replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") 
																						
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();
		
		// Remove quotes and  punctuation marks
		String normalizedExpected = expectdata.replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") 
																							
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();

		String[] words1 = normalizedExpected.split("\\s+");
		String[] words2 = normalizedActual.split("\\s+");

		List<String> differences = new ArrayList<>();

		int maxLen = Math.max(words1.length, words2.length);
		for (int i = 0; i < maxLen; i++) {
			String w1 = i < words1.length ? words1[i] : "";
			String w2 = i < words2.length ? words2[i] : "";
			if (!w1.equals(w2)) {
				differences.add("Word difference at position " + (i + 1) + ": '" + w1 + "' vs '" + w2 + "'");
				error("Word difference at position " + (i + 1) + ": '" + w1 + "' vs '" + w2 + "'");
			}
		}

		if (differences.isEmpty()) {
			System.out.println("✅ The content is verified - both are identical.");
		} else {
			System.out.println("❌ The content is mismatched. Differences found:\n");
			differences.forEach(System.out::println);

		}
	}

	public static String scrTimeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm").format(new Date());
	public Logger log = Logger.getLogger(this.getClass());
	public static String date = new SimpleDateFormat("yyyy.MM.dd").format(new Date());
	public String logFileName = "logs/" + date + "-log/" + scrTimeStamp + " - "+filename+".log";

	public Logger info(String message) {

		try {
			if (log.getAppender("FileLogger") == null) { // ✅ add only once
				RollingFileAppender rollingFileAppender = new RollingFileAppender();
				rollingFileAppender.setName("FileLogger");
				rollingFileAppender.setFile(logFileName);
				rollingFileAppender.setMaxFileSize("5MB");
				rollingFileAppender.setMaxBackupIndex(10);
				rollingFileAppender.setLayout(new PatternLayout("%d{ISO8601} %-5p %c{1} - %m%n"));
				rollingFileAppender.activateOptions();
				log.addAppender(rollingFileAppender);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		log.info(message);
		System.out.println(message);
		return log;
	}

	public Logger error(String message) {

		try {
			if (log.getAppender("FileLogger") == null) { // ✅ add only once
				RollingFileAppender rollingFileAppender = new RollingFileAppender();
				rollingFileAppender.setName("FileLogger");
				rollingFileAppender.setFile(logFileName);
				rollingFileAppender.setMaxFileSize("5MB");
				rollingFileAppender.setMaxBackupIndex(10);
				rollingFileAppender.setLayout(new PatternLayout("%d{ISO8601} %-5p %c{1} - %m%n"));
				rollingFileAppender.activateOptions();
				log.addAppender(rollingFileAppender);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		log.error(message);
		return log;
	}

	static class LinkEntry {
		public String linkText;
		public String url;
	}

	public void compareLinks(String response, String questionid) throws Exception {

		// ======= 1. PARSE <a> TAGS =======
		Document doc = Jsoup.parse(response);
		Elements links = doc.select("a");

		// ======= 2. READ JSON ARRAY =======
		ObjectMapper mapper = new ObjectMapper();

		List<LinkEntry> storedLinks = mapper.readValue(
				new File(System.getProperty("user.dir") + "\\links\\" + linkfilename + ".json"),
				new TypeReference<List<LinkEntry>>() {
				});

		// ======= 3. COMPARE EACH API LINK =======
		for (Element link : links) {

			String apiText = link.text().trim();
			String apiUrl = link.absUrl("href").trim();

			if (apiText.equalsIgnoreCase("YES") || apiText.equalsIgnoreCase("NO")) {
				continue;
			}
			info("Actual link - " + apiText + ":" + apiUrl);

			// Search for matching JSON linkText
			LinkEntry match = storedLinks.stream().filter(x -> x.linkText.equalsIgnoreCase(apiText)).findFirst()
					.orElse(null);

			if (match == null) {
				info("⚠ No matching linkText found in JSON");
				continue;
			}

			info("Expect link - " + match.linkText + ":" + match.url);

			// Compare URL
			if (apiUrl.equalsIgnoreCase(match.url)) {
				info("✔ MATCHED: URL is correct");
			} else {
				info("✘ URL MISMATCH -" + questionid + " - Expected:" + match.url + "Actual:" + apiUrl);
				Assert.fail();
			}
		}
	}
}
