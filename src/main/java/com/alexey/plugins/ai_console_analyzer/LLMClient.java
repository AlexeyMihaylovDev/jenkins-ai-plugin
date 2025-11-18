package com.alexey.plugins.ai_console_analyzer;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Универсальный клиент для работы с LLM API (OpenAI, Claude, Gemini)
 */
public class LLMClient {
    private static final Logger LOGGER = Logger.getLogger(LLMClient.class.getName());
    
    private final String provider;
    private final String apiKey;
    private final String model;
    private final String ollamaUrl;
    private static final int MAX_LOG_LENGTH = 6000;

    public LLMClient(String provider, String apiKey, String model) {
        this(provider, apiKey, model, "http://localhost:11434");
    }

    public LLMClient(String provider, String apiKey, String model, String ollamaUrl) {
        this.provider = provider != null ? provider.toLowerCase() : "openai";
        this.apiKey = apiKey;
        this.model = model != null ? model : getDefaultModel(this.provider);
        this.ollamaUrl = ollamaUrl != null && !ollamaUrl.isEmpty() ? ollamaUrl : "http://localhost:11434";
    }

    public String analyze(String consoleOutput) throws IOException {
        // Ollama не требует API ключ
        if (!"ollama".equals(provider) && (apiKey == null || apiKey.isEmpty())) {
            throw new IllegalArgumentException("API key is required");
        }

        // Ограничиваем длину лога
        String truncatedLog = consoleOutput.length() > MAX_LOG_LENGTH 
            ? consoleOutput.substring(0, MAX_LOG_LENGTH) + "\n... (truncated)"
            : consoleOutput;

        String prompt = buildPrompt(truncatedLog);
        String endpoint = getEndpoint();
        String payload = buildPayload(prompt);
        
        HttpURLConnection conn = createConnection(endpoint);
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(payload.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            String errorBody = readErrorResponse(conn);
            throw new IOException(String.format("API request failed with code %d: %s", responseCode, errorBody));
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            String response = sb.toString();
            
            // Обработка ответа Ollama (формат отличается)
            if ("ollama".equals(provider)) {
                return parseOllamaResponse(response);
            }
            
            return parseResponse(response);
        }
    }

    private String getEndpoint() {
        if ("openai".equals(provider)) {
            return "https://api.openai.com/v1/chat/completions";
        } else if ("claude".equals(provider) || "anthropic".equals(provider)) {
            return "https://api.anthropic.com/v1/messages";
        } else if ("gemini".equals(provider)) {
            return "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
        } else if ("ollama".equals(provider)) {
            return ollamaUrl + "/api/generate";
        } else {
            throw new IllegalArgumentException("Unsupported provider: " + provider);
        }
    }

    private String getDefaultModel(String provider) {
        if ("openai".equals(provider)) {
            return "gpt-4o-mini";
        } else if ("claude".equals(provider) || "anthropic".equals(provider)) {
            return "claude-3-sonnet-20240229";
        } else if ("gemini".equals(provider)) {
            return "gemini-pro";
        } else if ("ollama".equals(provider)) {
            return "llama3.1";
        } else {
            return "gpt-4o-mini";
        }
    }

    private String buildPrompt(String consoleOutput) {
        return "Analyze this Jenkins build log. Extract main errors, causes, and fix suggestions. " +
               "Format your response as JSON with keys: 'summary', 'errors', 'causes', 'suggestions'. " +
               "Build log:\n\n" + consoleOutput;
    }

    private String buildPayload(String prompt) {
        String escapedPrompt = escapeJson(prompt);
        
        if ("openai".equals(provider)) {
            return String.format(
                "{\"model\": \"%s\", \"messages\": [{\"role\": \"user\", \"content\": \"%s\"}], \"max_tokens\": 1000}",
                model, escapedPrompt
            );
        } else if ("claude".equals(provider) || "anthropic".equals(provider)) {
            return String.format(
                "{\"model\": \"%s\", \"max_tokens\": 1000, \"messages\": [{\"role\": \"user\", \"content\": [{\"type\": \"text\", \"text\": \"%s\"}]}]}",
                model, escapedPrompt
            );
        } else if ("gemini".equals(provider)) {
            return String.format(
                "{\"contents\": [{\"parts\": [{\"text\": \"%s\"}]}]}",
                escapedPrompt
            );
        } else if ("ollama".equals(provider)) {
            return String.format(
                "{\"model\": \"%s\", \"prompt\": \"%s\", \"stream\": false}",
                model, escapedPrompt
            );
        } else {
            throw new IllegalArgumentException("Unsupported provider: " + provider);
        }
    }

    private HttpURLConnection createConnection(String endpoint) throws IOException {
        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(60000);
        conn.setDoOutput(true);

        if ("openai".equals(provider)) {
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        } else if ("claude".equals(provider) || "anthropic".equals(provider)) {
            conn.setRequestProperty("x-api-key", apiKey);
            conn.setRequestProperty("anthropic-version", "2023-06-01");
        } else if ("gemini".equals(provider)) {
            String urlWithKey = endpoint + "?key=" + apiKey;
            conn = (HttpURLConnection) new URL(urlWithKey).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);
            conn.setDoOutput(true);
        } else if ("ollama".equals(provider)) {
            // Ollama не требует API ключ для локальных запросов
            // Если нужна аутентификация, можно добавить позже
        }

        return conn;
    }

    private String readErrorResponse(HttpURLConnection conn) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (IOException e) {
            return "Could not read error response: " + e.getMessage();
        }
    }

    private String parseResponse(String response) {
        // Парсинг ответов от OpenAI, Claude, Gemini
        try {
            // OpenAI формат
            if (response.contains("\"choices\"")) {
                int start = response.indexOf("\"content\":\"") + 11;
                int end = response.indexOf("\"", start);
                if (end > start) {
                    String content = response.substring(start, end);
                    return unescapeJson(content);
                }
            }
            // Claude формат
            if (response.contains("\"content\"")) {
                int start = response.indexOf("\"text\":\"") + 8;
                int end = response.indexOf("\"", start);
                if (end > start) {
                    String content = response.substring(start, end);
                    return unescapeJson(content);
                }
            }
            // Gemini формат
            if (response.contains("\"text\"")) {
                int start = response.indexOf("\"text\":\"") + 8;
                int end = response.indexOf("\"", start);
                if (end > start) {
                    String content = response.substring(start, end);
                    return unescapeJson(content);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to parse response, returning raw", e);
        }
        return response;
    }
    
    private String parseOllamaResponse(String response) {
        // Ollama возвращает JSON с полем "response"
        try {
            int start = response.indexOf("\"response\":\"") + 12;
            int end = response.lastIndexOf("\"");
            if (end > start) {
                String content = response.substring(start, end);
                return unescapeJson(content);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to parse Ollama response", e);
        }
        return response;
    }
    
    private static String unescapeJson(String s) {
        return s.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

