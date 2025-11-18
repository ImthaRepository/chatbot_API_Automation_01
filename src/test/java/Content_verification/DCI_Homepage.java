package Content_verification;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import org.json.JSONArray;
import org.json.JSONObject;




public class DCI_Homepage {
	WebDriver driver;
	@Test //AI product Development
	public void contentcheck() {
		String content1="That must feel exhausting, carrying so much inside all the time. It’s okay to pause and ask why it’s happening. You might be emotionally overloaded. Start with this short video on dealing with stress. Then explore this more detailed guided program on Stress. Listen to these beautiful soundscapes to feel more calm and find clarity.";
		String content2="That must feel exhausting, carrying so much inside all the time. It’s okay to pause and ask why it’s happening. You might be emotionally overloaded. Start with this short video on dealing with stress. Then explore this more detailed guided program on stress. Listen to these beautiful soundscapes to feel more calm and find clarity.";	
//		driver=new ChromeDriver();
//		driver.manage().window().maximize();
//		driver.manage().deleteAllCookies();
//		driver.get("https://www.dotcominfoway.com/");
//		
//		WebElement contentElement = driver.findElement(By.xpath("//*[@id='Info-box-wrap-9305']//div[2]//p[2]"));
//		String actualContent= contentElement.getText();
//		
//		if (actualContent.equals(content1)) {
//			System.out.println(content1);
//			System.out.println(actualContent);
//			
//			System.out.println("The Content is verified");
//		} else {
//			System.out.println("The Content is Mismatched");
//			Assert.fail();
//		}
	    // Count characters
        int charCountWithSpaces = content1.length();
        int charCountWithoutSpaces = content1.replace(" ", "").length();

        int charCountWithSpaces1 = content2.length();
        int charCountWithoutSpaces1 = content2.replace(" ", "").length();
        
        System.out.println("Characters (with spaces): " + charCountWithSpaces);
        System.out.println("Characters (without spaces): " + charCountWithoutSpaces);
        
        System.out.println("Cont 2 Characters (with spaces): " + charCountWithSpaces1);
        System.out.println("Cont 2 Characters (without spaces): " + charCountWithoutSpaces1);
//		
		if (content2.equals(content1)) {
			System.out.println(content1);
			System.out.println(content2);
			System.out.println("The Content is verified");
		} else {
			System.out.println("The Content is  Mismatched");
			Assert.fail();
		}
		
		
	}
	 @DataProvider(name = "cleanCoUrls")
	    public Object[][] cleanCoUrls() {
	        return new Object[][]{
	            {"https://clean-co.com.au/"},
	            {"https://clean-co.com.au/contact/"},
	            {"https://clean-co.com.au/company/"},
	            {"https://clean-co.com.au/office-cleaning-sydney/"},
	            {"https://clean-co.com.au/strata-cleaning-sydney/"},
	            {"https://clean-co.com.au/medical-cleaning-sydney/"},
	            {"https://clean-co.com.au/gym-cleaning-sydney/"},
	            {"https://clean-co.com.au/childcare-cleaning-sydney/"},
	            {"https://clean-co.com.au/school-cleaning-sydney/"},
	            {"https://clean-co.com.au/carpet-cleaning-sydney/"},
	            {"https://clean-co.com.au/warehouse-cleaning-sydney/"},
	            {"https://clean-co.com.au/after-builders-cleaning-sydney/"},
	            {"https://clean-co.com.au/church-cleaning-sydney/"},
	            {"https://clean-co.com.au/green-cleaning-sydney/"},
	            {"https://clean-co.com.au/shopping-centre-cleaning-sydney/"},
	            {"https://clean-co.com.au/retail-cleaning-sydney/"},
	            {"https://clean-co.com.au/commercialcleaning-alexandria/"},
	            {"https://clean-co.com.au/commercialcleaning-blacktown/"},
	            {"https://clean-co.com.au/commercialcleaning-castle-hill/"},
	            {"https://clean-co.com.au/commercialcleaning-liverpool/"},
	            {"https://clean-co.com.au/commercialcleaning-mascot/"},
	            {"https://clean-co.com.au/commercialcleaning-north-ryde/"},
	            {"https://clean-co.com.au/commercialcleaning-north-sydney/"},
	            {"https://clean-co.com.au/commercialcleaning-parramatta/"},
	            {"https://clean-co.com.au/commercialcleaning-penrith/"},
	            {"https://clean-co.com.au/commercialcleaning-seven-hills/"},
	            {"https://clean-co.com.au/commercialcleaning-surry-hills/"},
	            {"https://clean-co.com.au/commercialcleaning-wetherill-park/"},
	            {"https://clean-co.com.au/blog/"}
	        };
	    }

	    @BeforeTest ()
	    public void setup() {
	        driver = new ChromeDriver();
	        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
	        driver.manage().window().maximize();
	        
	    }
//	    https://sitebulb.com/hints/on-page/images-with-missing-alt-text/
	    //@Test (priority = 3)
	    public void verifyImageAltAttributes() {
	         // <-- Change URL here

	        // Get all <img> elements on the page
	       
	    }
	    
	    @Test (priority = 1, dataProvider =  "cleanCoUrls")
	    public void verifyPageContent(String url) {
	

	    	  try {
	              driver.get(url);
	              // Locate all JSON-LD <script> tags
	              List<WebElement> jsonScripts = driver.findElements(
	                      By.xpath("//head//script[@type='application/ld+json']")
	              );

	              Assert.assertTrue(jsonScripts.size() > 0, "❌ No JSON-LD scripts found in <head>");

	              boolean matchFound = false;

	              for (WebElement script : jsonScripts) {
	                  String jsonText = script.getAttribute("innerHTML").trim();

	                JSONObject jsonObject = new JSONObject(jsonText);

	                  // Validate Organization Schema
	                  if (jsonObject.has("@type") && jsonObject.getString("@type").equals("Organization")) {
	                      System.out.println("✅ Found Organization schema");

	                      Assert.assertEquals(jsonObject.getString("name"), "Clean Co");
	                      Assert.assertEquals(jsonObject.getString("alternateName"), "Clean Co Commercial Cleaning Experts");
	                      Assert.assertEquals(jsonObject.getString("url"), "https://clean-co.com.au/");
	                      Assert.assertEquals(jsonObject.getString("logo"), "https://clean-co.com.au/wp-content/themes/CleanCo/assets/images/logo.png");

	                      // Validate contactPoint object
	                      JSONObject contactPoint = jsonObject.getJSONObject("contactPoint");
	                      Assert.assertEquals(contactPoint.getString("telephone"), "+61-1291894164");
	                      Assert.assertEquals(contactPoint.getString("contactType"), "customer service");
	                      Assert.assertEquals(contactPoint.getString("areaServed"), "AU");
	                      Assert.assertEquals(contactPoint.getString("availableLanguage"), "en");

	                      // Validate sameAs links
	                      JSONArray sameAsArray = jsonObject.getJSONArray("sameAs");
	                      Assert.assertTrue(sameAsArray.toList().contains("https://www.facebook.com/cleancosydney/"));
	                      Assert.assertTrue(sameAsArray.toList().contains("https://x.com/cleancoau"));
	                      Assert.assertTrue(sameAsArray.toList().contains("https://www.linkedin.com/company/clean-co-au/"));
	                      Assert.assertTrue(sameAsArray.toList().contains("https://au.pinterest.com/cleancoau/"));
	                      Assert.assertTrue(sameAsArray.toList().contains("https://www.instagram.com/clean_co.au"));

	                      matchFound = true;
	                      break;
	                  }
	              }

	              Assert.assertTrue(matchFound, "❌ Expected Organization JSON-LD not found!");

	          } catch (Exception e) {
	              e.printStackTrace();
	              Assert.fail("❌ Exception occurred during JSON-LD validation: " + e.getMessage());
	          }
	    	  

	    	  try {

	              // Locate all JSON-LD <script> tags
	              List<WebElement> jsonScripts = driver.findElements(
	                      By.xpath("//head//script[@type='application/ld+json']")
	              );

	              Assert.assertTrue(jsonScripts.size() > 0, "❌ No JSON-LD scripts found in <head>");

	              boolean matchFound = false;

	              for (WebElement script : jsonScripts) {
	                  String jsonText = script.getAttribute("innerHTML").trim();

	                JSONObject jsonObject = new JSONObject(jsonText);

	                  // Validate Organization Schema
	                if (jsonObject.has("@type") && jsonObject.getString("@type").equals("LocalBusiness")) {
	                    System.out.println("✅ Found LocalBusiness schema");

	                    // Validate main fields
	                    Assert.assertEquals(jsonObject.getString("name"), "Clean Co");
	                    Assert.assertEquals(jsonObject.getString("image"), "https://clean-co.com.au/wp-content/themes/CleanCo/assets/images/logo.png");
	                    Assert.assertEquals(jsonObject.getString("url"), "https://clean-co.com.au/");
	                    Assert.assertEquals(jsonObject.getString("telephone"), "61 0291894164");

	                    // Validate Address object
	                    JSONObject addressObject = jsonObject.getJSONObject("address");
	                    Assert.assertEquals(addressObject.getString("@type"), "PostalAddress");
	                    Assert.assertEquals(addressObject.getString("streetAddress"), "Level 1, 457–459 Elizabeth Street");
	                    Assert.assertEquals(addressObject.getString("addressLocality"), "Sydney, NSW, Australia");
	                    Assert.assertEquals(addressObject.getString("addressRegion"), "NSW");
	                    Assert.assertEquals(addressObject.getString("postalCode"), "2010");
	                    Assert.assertEquals(addressObject.getString("addressCountry"), "AU");

	                    matchFound = true;
	                    break;
	                }

	              }

	              Assert.assertTrue(matchFound, "❌ Expected Organization JSON-LD not found!");

	          } catch (Exception e) {
	              e.printStackTrace();
	              Assert.fail("❌ Exception occurred during JSON-LD validation: " + e.getMessage());
	          }
	    	  
	    	  
	    	  
	    	  List<WebElement> images = driver.findElements(By.tagName("img"));
		        System.out.println("Total Images found: " + images.size());

		        boolean allImagesHaveAlt = true;

		        for (WebElement img : images) {
		            String altText = img.getAttribute("alt");

		            if (altText == null || altText.trim().isEmpty()) {
		                allImagesHaveAlt = false;
		                System.out.println("⚠️ Image missing ALT text: " + img.getAttribute("src"));
		            }
		        }

		        // Test will fail if any image is missing alt text
		        Assert.assertTrue(allImagesHaveAlt, "Some images are missing ALT attributes!");
		        System.out.println("✅ All images have ALT attributes.");
	    }

	  //  @Test (priority = 2)
	    public void verifyPageContent1() {
	

	    }
	    @AfterTest
	    public void tearDown() {
	        if (driver != null) {
	            driver.quit();
	        }
	    }
}
