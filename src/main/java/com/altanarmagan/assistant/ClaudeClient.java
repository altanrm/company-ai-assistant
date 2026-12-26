package com.altanarmagan.assistant;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/** Sends a question and the matching paragraphs to the Claude API (Messages API) and returns the answer. */
public class ClaudeClient {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String SYSTEM_PROMPT =
            "You help the employees of Orbis Market, an online shop. "
            + "Answer only with the information in the company documents you are given, and keep it short. "
            + "If the documents don't contain the answer, say that you don't know.";

    private final String apiKey;
    private final String model;
    private final HttpClient http = HttpClient.newHttpClient();

    public ClaudeClient(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    public String ask(String question, List<Paragraph> paragraphs) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(question, paragraphs)))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Claude API returned " + response.statusCode() + ": " + response.body());
        }
        return readAnswer(response.body());
    }

    /** Puts the paragraphs and the question into one message. */
    String buildRequestBody(String question, List<Paragraph> paragraphs) {
        StringBuilder prompt = new StringBuilder("Company documents:\n\n");
        for (Paragraph p : paragraphs) {
            prompt.append("[").append(p.source()).append("]\n").append(p.text()).append("\n\n");
        }
        prompt.append("Question: ").append(question);

        JSONObject message = new JSONObject()
                .put("role", "user")
                .put("content", prompt.toString());
        JSONObject body = new JSONObject()
                .put("model", model)
                .put("max_tokens", 500)
                .put("system", SYSTEM_PROMPT)
                .put("messages", new JSONArray().put(message));
        return body.toString();
    }

    /** Takes the answer text out of the JSON the API sends back. */
    static String readAnswer(String responseBody) {
        JSONArray content = new JSONObject(responseBody).getJSONArray("content");
        StringBuilder answer = new StringBuilder();
        for (int i = 0; i < content.length(); i++) {
            JSONObject block = content.getJSONObject(i);
            if (block.getString("type").equals("text")) {
                answer.append(block.getString("text"));
            }
        }
        return answer.toString();
    }
}
