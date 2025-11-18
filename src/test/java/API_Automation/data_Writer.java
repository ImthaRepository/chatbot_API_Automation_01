package API_Automation;

import org.apache.poi.xwpf.usermodel.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.io.FileWriter;
import java.util.HashSet;
import java.util.Set;


public class data_Writer {
	@Test
	public void linkprint() {
		
		String filePath = "C:\\Users\\Ram prathees\\eclipse-workspace\\DCI.ChatBot_Automation\\Copy of Bot questions final.docx";
     //   String filePath = System.getProperty("user.dir")+"\\Copy of Bot questions final.docx";  // path to your Word document
        JSONArray jsonArray = new JSONArray();
        Set<String> uniqueTexts = new HashSet<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {

            for (XWPFParagraph paragraph : document.getParagraphs()) {

                for (IRunElement run : paragraph.getIRuns()) {

                    if (run instanceof XWPFHyperlinkRun hyperlinkRun) {

                        String linkText = hyperlinkRun.text();
                        String url = hyperlinkRun.getHyperlink(document).getURL();

                        if (linkText == null || url == null)
                            continue;

                        linkText = linkText.trim();
                        url = url.trim();

                        // ignore duplicate link text
                        if (uniqueTexts.contains(linkText))
                            continue;

                        uniqueTexts.add(linkText);

                        JSONObject obj = new JSONObject();
                        obj.put("linkText", linkText);
                        obj.put("url", url);

                        jsonArray.put(obj);
                    }
                }
            }

            // Write to JSON file
            try (FileWriter file = new FileWriter(System.getProperty("user.dir")+"\\adultlink.json")) {
                file.write(jsonArray.toString(4));
            }

            System.out.println("✔ Link extraction complete! File saved: word_links.json");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	   
	}


