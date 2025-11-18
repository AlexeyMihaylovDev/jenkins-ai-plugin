package com.alexey.plugins.ai_console_analyzer;

import hudson.Extension;
import jenkins.model.GlobalConfiguration;
import net.sf.json.JSONObject;
import org.kohsuke.stapler.StaplerRequest;

/**
 * Глобальная конфигурация плагина в Jenkins UI
 */
@Extension
public class AIConsoleAnalyzerConfiguration extends GlobalConfiguration {

    private boolean enabled = false;
    private String provider = "openai";
    private String apiKey = "";
    private String model = "";
    private String ollamaUrl = "http://localhost:11434";

    public AIConsoleAnalyzerConfiguration() {
        load();
    }

    public static AIConsoleAnalyzerConfiguration get() {
        return GlobalConfiguration.all().get(AIConsoleAnalyzerConfiguration.class);
    }

    @Override
    public String getDisplayName() {
        return "AI Console Analyzer";
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        if (model == null || model.isEmpty()) {
            return getDefaultModel(provider);
        }
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getOllamaUrl() {
        if (ollamaUrl == null || ollamaUrl.isEmpty()) {
            return "http://localhost:11434";
        }
        return ollamaUrl;
    }

    public void setOllamaUrl(String ollamaUrl) {
        this.ollamaUrl = ollamaUrl;
    }

    private String getDefaultModel(String provider) {
        if (provider == null) {
            return "gpt-4o-mini";
        }
        String providerLower = provider.toLowerCase();
        if ("openai".equals(providerLower)) {
            return "gpt-4o-mini";
        } else if ("claude".equals(providerLower) || "anthropic".equals(providerLower)) {
            return "claude-3-sonnet-20240229";
        } else if ("gemini".equals(providerLower)) {
            return "gemini-pro";
        } else if ("ollama".equals(providerLower)) {
            return "llama3.1";
        } else {
            return "gpt-4o-mini";
        }
    }

    @Override
    public boolean configure(StaplerRequest req, JSONObject json) {
        try {
            enabled = json.optBoolean("enabled", false);
            provider = json.optString("provider", "openai");
            apiKey = json.optString("apiKey", "");
            model = json.optString("model", "");
            ollamaUrl = json.optString("ollamaUrl", "http://localhost:11434");

            save();
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save configuration: " + e.getMessage(), e);
        }
    }
}

