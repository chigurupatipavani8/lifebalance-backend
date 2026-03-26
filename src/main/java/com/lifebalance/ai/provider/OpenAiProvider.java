package com.lifebalance.ai.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifebalance.ai.enums.AiRole;
import com.lifebalance.chat.entity.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "openai", matchIfMissing = true)
public class OpenAiProvider implements AiProvider {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.model:gpt-4o}")
    private String model;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String chat(List<ChatMessage> history, String systemPrompt) {
        try {
            String requestBody = buildRequestBody(history, systemPrompt);
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpResponse<String> response = httpClient.send(request, 
                HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("OpenAI API error: " + response.statusCode() + 
                    " - " + response.body());
            }

            return parseResponse(response.body());
            
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Failed to call OpenAI API", e);
        }
    }

    private String buildRequestBody(List<ChatMessage> history, String systemPrompt) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        jsonBuilder.append("\"model\":\"").append(model).append("\",");
        jsonBuilder.append("\"messages\":[");
        
        // Add system message
        jsonBuilder.append("{");
        jsonBuilder.append("\"role\":\"system\",");
        jsonBuilder.append("\"content\":").append(objectMapper.writeValueAsString(systemPrompt));
        jsonBuilder.append("}");
        
        // Add history
        for (ChatMessage msg : history) {
            jsonBuilder.append(",{");
            jsonBuilder.append("\"role\":\"").append(mapRole(msg.getRole())).append("\",");
            jsonBuilder.append("\"content\":").append(objectMapper.writeValueAsString(msg.getMessage()));
            jsonBuilder.append("}");
        }
        
        jsonBuilder.append("]");
        jsonBuilder.append("}");
        
        return jsonBuilder.toString();
    }

    private String parseResponse(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode choices = root.get("choices");
        if (choices != null && choices.isArray() && choices.size() > 0) {
            JsonNode firstChoice = choices.get(0);
            JsonNode message = firstChoice.get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null) {
                    return content.asText();
                }
            }
        }
        throw new RuntimeException("Invalid response format from OpenAI API");
    }

    private String mapRole(AiRole role) {
        return switch (role) {
            case USER -> "user";
            case ASSISTANT -> "assistant";
        };
    }
}
