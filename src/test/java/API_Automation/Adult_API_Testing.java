package API_Automation;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
//import java.util.Map;
import org.jsoup.Jsoup;

public class Adult_API_Testing {


	
	 private static final String UNWANTED_SUFFIX = "Would you like more resources? Yes No";

//	    @DataProvider(name = "formDataProvider")
//	    public Iterator<Object[]> getFormData() throws Exception {
//	        JSONParser parser = new JSONParser();
//	        Object obj = parser.parse(new FileReader(System.getProperty("user.dir")+"\\teen.json"));
//	        org.json.simple.JSONArray dataArray = (org.json.simple.JSONArray) obj;
//
//	        return dataArray.stream()
//	                .map(entry -> new Object[]{entry})
//	                .iterator();
//	    }

	 @DataProvider(name = "formDataProvider")
	 public Iterator<Object[]> getFormData() throws Exception {
	     // Define start and end index (you can make these configurable)
	     int startIndex =1; // inclusive
	     int endIndex = 3;   // exclusive

	     JSONParser parser = new JSONParser();
	     Object obj = parser.parse(new FileReader(System.getProperty("user.dir") + "\\teen.json"));
	     org.json.simple.JSONArray dataArray = (org.json.simple.JSONArray) obj;

	     // Ensure bounds are valid
	     if (startIndex < 0) startIndex = 0;
	     if (endIndex > dataArray.size()) endIndex = dataArray.size();
	     if (startIndex >= endIndex) {
	         throw new IllegalArgumentException("Invalid range: startIndex >= endIndex");
	     }

	     // Extract subset of JSON objects
	     List<Object[]> subset = new ArrayList<>();
	     for (int i = startIndex; i <= endIndex; i++) {
	         subset.add(new Object[]{dataArray.get(i)});
	     }

	     return subset.iterator();
	 }

	 
	   @Test(dataProvider = "formDataProvider")
	    public void testFormDataAPI(Object data) {
	        JSONObject jsonData = (JSONObject) data;

	        // Send API request
	        Response response = RestAssured.given()
	                .baseUri("http://65.0.250.241:5030/chat") // Replace with your endpoint
	                .formParam("message", jsonData.get("question"))     
	                .post();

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
	        compareField("response","answer", responseJson, jsonData);
	        //compareField("email", responseJson, jsonData);

	        // Optional password check
//	        if (responseJson.containsKey("password")) {
//	            compareField("password", responseJson, jsonData);
//	        }

	        System.out.println("✅ Test passed for user: " + jsonData.get("question"));
	    }

//	    private void compareField(String field, String res, JSONObject responseJson, JSONObject inputJson) {
//	        if (!responseJson.containsKey(field)) {
//	            throw new AssertionError("❌ Response missing field: " + field);
//	        }
//
//	        String rawValue = responseJson.get(field).toString();
//
//	        // Remove HTML tags
//	        String cleanText = Jsoup.parse(rawValue).text().trim();
//	        System.out.println("Cleaned Text: " + cleanText);
//
//	        // Remove unwanted trailing static text (if present)
//	        if (cleanText.endsWith(UNWANTED_SUFFIX)) {
//	            cleanText = cleanText.substring(0, cleanText.length() - UNWANTED_SUFFIX.length()).trim();
//	            System.out.println("Trimmed Unwanted Suffix: " + cleanText);
//	        }
//	        System.out.println("Expected Text: " + inputJson.get(res).toString().trim());
//	        // Compare cleaned text with expected data
//	       
//	        Assert.assertEquals(cleanText, inputJson.get(res).toString().trim(),
//	                "❌ Mismatch in field: " + field);
//	    }
	   

	   private void compareField(String field, String res, JSONObject responseJson, JSONObject inputJson) {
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
	       contentcheck(inputJson.get(res).toString().trim(),cleanText);

	       // Normalize both strings before comparison:
	       // 1. Convert to lowercase (ignore case)
	       // 2. Remove single and double quotes (ignore punctuation)
	       String normalizedActual = cleanText.toLowerCase().replaceAll("[\"'\\[\\]]", "");
	       String normalizedExpected = expectedText.toLowerCase().replaceAll("[\"'\\[\\]]", "");


	       System.out.println("Normalized Actual: " + normalizedActual);
	       System.out.println("Normalized Expected: " + normalizedExpected);

	       // Compare normalized versions
	       Assert.assertEquals(normalizedActual, normalizedExpected,
	               "❌ Mismatch in field (case/quotes ignored): " + field);
	   }

	//    
	    public void contentcheck(String expectdata,String response) {
//	        expectdata = "That must feel exhausting, carrying so much inside all the time. It’s okay to pause and ask why it’s happening. You might be emotionally overloaded. Start with this short video on dealing with stress. Then explore this more detailed guided program on Stress. Listen to these beautiful soundscapes to feel more calm and find clarity.";
//	        response = "That must feel exhausting, Carrying so much inside all the time. It’s okay to pause and ask why it’s happening. You might be emotionally overloaded. Start with this short video on dealing with stress. Then explore this more detailed guided program on stress. Listen to these beautiful soundscapes to feel more calm and find clarity.";

	        // Split both contents by spaces to compare word by word
	        String[] words1 = expectdata.split("\\s+");
	        String[] words2 = response.split("\\s+");

	        List<String> differences = new ArrayList<>();

	        int maxLen = Math.max(words1.length, words2.length);
	        for (int i = 0; i < maxLen; i++) {
	            String w1 = i < words1.length ? words1[i] : "";
	            String w2 = i < words2.length ? words2[i] : "";
	            if (!w1.equals(w2)) {
	                differences.add("Word difference at position " + (i + 1) + ": '" + w1 + "' vs '" + w2 + "'");
	            }
	        }

	        if (differences.isEmpty()) {
	            System.out.println("✅ The content is verified - both are identical.");
	        } else {
	            System.out.println("❌ The content is mismatched. Differences found:\n");
	            differences.forEach(System.out::println);
	           
	        }
	    }	
			
		}



