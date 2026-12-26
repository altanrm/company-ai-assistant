package com.altanarmagan.assistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class ClaudeClientTest {

    @Test
    void requestContainsTheQuestionAndTheParagraphs() {
        ClaudeClient client = new ClaudeClient("test-key", "claude-haiku-5-5");
        List<Paragraph> paragraphs = List.of(new Paragraph("returns-and-refunds.txt", "Refund timing: up to 10 days."));

        JSONObject body = new JSONObject(client.buildRequestBody("How long does a refund take?", paragraphs));

        assertEquals("claude-haiku-5-5", body.getString("model"));
        String content = body.getJSONArray("messages").getJSONObject(0).getString("content");
        assertTrue(content.contains("Refund timing: up to 10 days."));
        assertTrue(content.contains("Question: How long does a refund take?"));
    }

    @Test
    void readsTheAnswerFromTheResponse() {
        String response = """
                {"id": "msg_1", "type": "message", "role": "assistant",
                 "content": [{"type": "text", "text": "Card refunds take 3 to 10 business days."}],
                 "stop_reason": "end_turn"}
                """;
        assertEquals("Card refunds take 3 to 10 business days.", ClaudeClient.readAnswer(response));
    }
}
