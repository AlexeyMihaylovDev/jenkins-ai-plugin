package com.alexey.plugins.ai_console_analyzer;

import hudson.Extension;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.model.listeners.RunListener;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * RunListener для перехвата завершения билда и анализа консольного вывода через LLM
 */
@Extension
public class AIConsoleAnalyzer extends RunListener<Run<?,?>> {
    private static final Logger LOGGER = Logger.getLogger(AIConsoleAnalyzer.class.getName());

    @Override
    public void onStarted(Run<?, ?> run, TaskListener listener) {
        // Добавляем Action сразу при старте билда для отображения в UI
        run.addAction(new AIConsoleAnalysisAction(run));
        
        AIConsoleAnalyzerConfiguration config = AIConsoleAnalyzerConfiguration.get();
        if (config != null && config.isEnabled()) {
            listener.getLogger().println("[AI Console Analyzer] Plugin is enabled. Analysis will run automatically after build completion.");
            listener.getLogger().println("[AI Console Analyzer] You can also manually trigger analysis from the sidebar or visit: " + run.getUrl() + "ai-console-analyzer/");
        } else {
            listener.getLogger().println("[AI Console Analyzer] Plugin is disabled. Enable it in Manage Jenkins → Configure System → AI Console Analyzer");
        }
    }

    @Override
    public void onCompleted(Run<?, ?> run, TaskListener listener) {
        listener.getLogger().println("[AI Console Analyzer] Starting analysis...");
        
        AIConsoleAnalyzerConfiguration config = AIConsoleAnalyzerConfiguration.get();
        if (config == null || !config.isEnabled()) {
            listener.getLogger().println("[AI Console Analyzer] Plugin is disabled. Skipping analysis.");
            return;
        }

        String provider = config.getProvider();
        String apiKey = config.getApiKey();
        String model = config.getModel();

        if (apiKey == null || apiKey.isEmpty()) {
            listener.getLogger().println("[AI Console Analyzer] ERROR: API key is not configured. Please configure it in Manage Jenkins → Configure System.");
            return;
        }

        try {
            // Получаем весь консольный вывод
            String consoleOutput = getConsoleOutput(run);
            
            if (consoleOutput == null || consoleOutput.trim().isEmpty()) {
                listener.getLogger().println("[AI Console Analyzer] Console output is empty. Skipping analysis.");
                return;
            }

            listener.getLogger().println("[AI Console Analyzer] Sending log to " + provider + " (" + model + ")...");

            // Создаем клиент и отправляем запрос
            String ollamaUrl = config.getOllamaUrl();
            LLMClient client = new LLMClient(provider, apiKey, model, ollamaUrl);
            String result = client.analyze(consoleOutput);

            // Сохраняем результат в файл
            File analysisFile = new File(run.getRootDir(), "ai_analysis.json");
            try (FileWriter fw = new FileWriter(analysisFile, StandardCharsets.UTF_8)) {
                fw.write(result);
            }

            // Добавляем действие для отображения в UI
            run.addAction(new AIAnalysisAction(run));
            
            listener.getLogger().println("[AI Console Analyzer] Analysis completed successfully. Check the 'AI Analysis' tab.");

        } catch (Exception e) {
            String errorMsg = "AI Console Analyzer failed: " + e.getMessage();
            listener.getLogger().println("[AI Console Analyzer] ERROR: " + errorMsg);
            LOGGER.log(Level.WARNING, "AI Console Analyzer failed for build " + run.getFullDisplayName(), e);
            
            // Сохраняем ошибку для отображения в UI
            try {
                File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
                try (FileWriter fw = new FileWriter(errorFile, StandardCharsets.UTF_8)) {
                    fw.write("{\"error\": \"" + escapeJson(e.getMessage()) + "\"}");
                }
                run.addAction(new AIAnalysisAction(run));
                run.addAction(new AIConsoleAnalysisAction(run));
            } catch (IOException ioException) {
                LOGGER.log(Level.SEVERE, "Failed to save error information", ioException);
            }
        }
    }

    private String getConsoleOutput(Run<?, ?> run) {
        try {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(run.getLogInputStream(), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            }
            return sb.toString();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read console output", e);
            return null;
        }
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}

