package AI_Analysis;

import okhttp3.*;
import okio.ByteString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import okhttp3.*;
import okio.ByteString;
import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Path;

public class GeminiImageValidator {

    private static final String API_KEY = "AIzaSyCkrZuHY7e-61_-VBGs-qsFmUcmiLPOGyI";
    private static final String MODEL = "gemini-2.0-flash"; // <-- VALID MODEL
    private static final String URL =
            "https://generativelanguage.googleapis.com/v1/models/" + MODEL + ":generateContent?key=" + API_KEY;

    public static void main(String[] args) throws Exception {
        String imagePath  = "C:\\GIT\\temp1.png";
        String response = AIAnalysis(imagePath);
        System.out.println("AI response : "+response);
    }
    public static String AIAnalysis(String imagePath) throws IOException {
        OkHttpClient client = new OkHttpClient();

        // Load image file
        byte[] imageBytes = Files.readAllBytes(Path.of(imagePath));
        String base64Image = ByteString.of(imageBytes).base64();

        // Create JSON request
        String json = """
        {
          "contents": [
            {
              "parts": [
                { "text": "Analyze the screenshot and extract only the visible error message shown on the webpage, if any.
                    Rules:
                    - If an error message is visible, return only the main error text with field name (do not analyze UI, UX, layout, or suggest improvements).
                    - If no error message is visible, respond exactly with: No Issue found
                    - Do not include explanations, JSON responses, or extra wording.
                    - Output plain text only.
                    " },
                {
                  "inline_data": {
                    "mime_type": "image/png",
                    "data": "%s"
                  }
                }
              ]
            }
          ]
        }
        """.formatted(base64Image);

        RequestBody body = RequestBody.create(
                json,
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(URL)
                .post(body)
                .build();

        Response response = client.newCall(request).execute();
        //System.out.println("Response:\n" + response.body().string());
        String responseBody = response.body().string();
        System.out.println("Gemini Response: " + responseBody);
        return extractTextFromResponse(responseBody);
    }
    private static String extractTextFromResponse(String json) {
        JSONObject obj = new JSONObject(json);
        JSONArray candidates = obj.optJSONArray("candidates");
        if (candidates != null && !candidates.isEmpty()) {
            JSONObject content = candidates.getJSONObject(0).optJSONObject("content");
            if (content != null) {
                JSONArray parts = content.optJSONArray("parts");
                if (parts != null && !parts.isEmpty()) {
                    return parts.getJSONObject(0).optString("text", "No text found");
                }
            }
        }
        return "No valid response found.";
    }
}
