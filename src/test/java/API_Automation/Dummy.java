package API_Automation;

import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.log4j.PatternLayout;
import org.apache.log4j.RollingFileAppender;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.jsoup.Jsoup;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class Dummy {
	private static final String UNWANTED_SUFFIX = "Would you like more resources? Yes No";

	@DataProvider(name = "formDataProvider")
	public Iterator<Object[]> getFormData() throws Exception {
		// Define start and end index (you can make these configurable)
		int startIndex = 0; // inclusive
		int endIndex = 3; // exclusive

		JSONParser parser = new JSONParser();
		Object obj = parser.parse(new FileReader(System.getProperty("user.dir") + "\\teen301-351.json"));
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
	public void testFormDataAPI(Object data) {
		JSONObject jsonData = (JSONObject) data;

		// Send API request
		Response response = RestAssured.given().baseUri("http://65.0.250.241:5010/chat") // Replace with your endpoint
				.formParam("message", jsonData.get("question")).post();

		System.out.println("Raw Response: " + response.prettyPrint());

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
			String questionid, String question) {
		if (!responseJson.containsKey(field)) {
			throw new AssertionError("❌ Response missing field: " + field);
		}

		String rawValue = responseJson.get(field).toString();

		// Remove HTML tags
		String cleanText = Jsoup.parse(rawValue).text().trim();
		System.out.println("Cleaned Text: " + cleanText);

		// Remove unwanted trailing static text (if present)
		if (cleanText.endsWith(UNWANTED_SUFFIX)) {
			cleanText = cleanText.substring(0, cleanText.length() - UNWANTED_SUFFIX.length()).trim();
			System.out.println("Trimmed Unwanted Suffix: " + cleanText);
		}

		String expectedText = inputJson.get(res).toString().trim();
		contentcheck(inputJson.get(res).toString().trim(), cleanText);

		// Normalize both strings before comparison:
		// 1. Convert to lowercase (ignore case)
		// 2. Remove single and double quotes (ignore punctuation)

		/*
		 * String normalizedActual = cleanText.toLowerCase().replaceAll("[\"'\\[\\]]",
		 * ""); String normalizedExpected =
		 * expectedText.toLowerCase().replaceAll("[\"'\\[\\]]", "");
		 */

		/*
		 * String normalizedActual = cleanText .toLowerCase()
		 * .replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") // Remove quotes and punctuation
		 * marks .replaceAll("\\.\\s+", ".") // Remove spaces after full stops
		 * .replaceAll("\\s{2,}", " ") // Reduce multiple spaces to single space
		 * .trim();
		 * 
		 * String normalizedExpected = expectedText .toLowerCase()
		 * .replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") // Remove quotes and punctuation
		 * marks .replaceAll("\\.\\s+", ".") // Remove spaces after full stops
		 * .replaceAll("\\s{2,}", " ") // Reduce multiple spaces to single space
		 * .trim();
		 */

		String normalizedActual = cleanText.toLowerCase().replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") // Remove quotes
																										// and
																										// punctuation
																										// marks
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();

		String normalizedExpected = expectedText.toLowerCase().replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") // Remove
																											// quotes
																											// and
																											// punctuation
																											// marks
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();

		System.out.println("Normalized Actual: " + normalizedActual);
		System.out.println("Normalized Expect: " + normalizedExpected);

		// Compare normalized versions
		if (normalizedActual.equals(normalizedExpected)) {
			info("✅ Match in field (case/quotes ignored) - " + questionid + " - " + question);

		} else {
			info("❌ Mismatch in field (case/quotes ignored) - " + questionid + " - " + question);
			Assert.assertEquals(normalizedActual, normalizedExpected);
		}

	}

	//
	public void contentcheck(String expectdata, String response) {
		// expectdata = "That must feel exhausting, carrying so much inside all the
		// time. It’s okay to pause and ask why it’s happening. You might be emotionally
		// overloaded. Start with this short video on dealing with stress. Then explore
		// this more detailed guided program on Stress. Listen to these beautiful
		// soundscapes to feel more calm and find clarity.";
		// response = "That must feel exhausting, Carrying so much inside all the time.
		// It’s okay to pause and ask why it’s happening. You might be emotionally
		// overloaded. Start with this short video on dealing with stress. Then explore
		// this more detailed guided program on stress. Listen to these beautiful
		// soundscapes to feel more calm and find clarity.";

		// Split both contents by spaces to compare word by word

		String normalizedActual = response.replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") // Remove quotes and punctuation
																						// marks
				.replaceAll("\\.\\s+", ".") // Remove spaces after full stops
				.trim();

		String normalizedExpected = expectdata.replaceAll("[\"'\\[\\]\\p{Pi}\\p{Pf}]", "") // Remove quotes and
																							// punctuation marks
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

	public Logger info(String message) {

		Logger log = Logger.getLogger(this.getClass());
		String date = new SimpleDateFormat("yyyy.MM.dd").format(new Date());
		String logFileName = "logs/" + date + "-log/" + scrTimeStamp + "- teen 301-351-.log";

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

		Logger log = Logger.getLogger(this.getClass());
		String date = new SimpleDateFormat("yyyy.MM.dd").format(new Date());
		String logFileName = "logs/" + date + "-log/" + scrTimeStamp + "- teen 301-351-.log";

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

}
