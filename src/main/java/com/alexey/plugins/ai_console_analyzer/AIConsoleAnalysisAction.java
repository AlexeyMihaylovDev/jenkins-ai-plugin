package com.alexey.plugins.ai_console_analyzer;

import hudson.model.Action;
import hudson.model.Run;
import org.kohsuke.stapler.HttpResponse;
import org.kohsuke.stapler.HttpResponses;
import org.kohsuke.stapler.StaplerRequest;
import org.kohsuke.stapler.interceptor.RequirePOST;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Action для запуска анализа вручную из Console Output
 */
public class AIConsoleAnalysisAction implements Action {
    private static final Logger LOGGER = Logger.getLogger(AIConsoleAnalysisAction.class.getName());
    private final Run<?, ?> run;

    public AIConsoleAnalysisAction(Run<?, ?> run) {
        this.run = run;
    }

    @Override
    public String getIconFileName() {
        return "/plugin/ai-console-analyzer/images/ai-icon.svg";
    }

    @Override
    public String getDisplayName() {
        return "AI Console Analyzer";
    }

    @Override
    public String getUrlName() {
        return "ai-console-analyzer";
    }

    public Run<?, ?> getRun() {
        return run;
    }

    /**
     * Проверить, доступен ли анализ
     */
    public boolean hasAnalysis() {
        File analysisFile = new File(run.getRootDir(), "ai_analysis.json");
        File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
        return analysisFile.exists() || errorFile.exists();
    }

    /**
     * Проверить, можно ли запустить анализ (билд завершен)
     */
    public boolean canAnalyze() {
        return run.isBuilding() == false;
    }

    /**
     * AJAX метод для запуска анализа (возвращает JSON)
     */
    @RequirePOST
    public HttpResponse doAnalyzeAjax(StaplerRequest request) {
        try {
            if (run.isBuilding()) {
                return HttpResponses.plainText("{\"success\": false, \"message\": \"Build is still running. Wait for it to complete.\"}");
            }

            AIConsoleAnalyzerConfiguration config = AIConsoleAnalyzerConfiguration.get();
            if (config == null || !config.isEnabled()) {
                return HttpResponses.plainText("{\"success\": false, \"message\": \"AI Console Analyzer is disabled. Please enable it in Manage Jenkins → Configure System.\"}");
            }

            String provider = config.getProvider();
            String apiKey = config.getApiKey();
            String model = config.getModel();

            if (apiKey == null || apiKey.isEmpty()) {
                return HttpResponses.plainText("{\"success\": false, \"message\": \"API key is not configured. Please configure it in Manage Jenkins → Configure System.\"}");
            }

            // Получаем консольный вывод
            String consoleOutput = getConsoleOutput(run);
            
            if (consoleOutput == null || consoleOutput.trim().isEmpty()) {
                return HttpResponses.plainText("{\"success\": false, \"message\": \"Console output is empty.\"}");
            }

            // Запускаем анализ
            String ollamaUrl = config.getOllamaUrl();
            LLMClient client = new LLMClient(provider, apiKey, model, ollamaUrl);
            String result = client.analyze(consoleOutput);

            // Сохраняем результат
            File analysisFile = new File(run.getRootDir(), "ai_analysis.json");
            try (FileWriter fw = new FileWriter(analysisFile, StandardCharsets.UTF_8)) {
                fw.write(result);
            }

            // Удаляем старую ошибку, если была
            File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
            if (errorFile.exists()) {
                errorFile.delete();
            }

            // Добавляем Action для отображения результатов
            run.addAction(new AIAnalysisAction(run));

            // Возвращаем JSON с результатом
            return HttpResponses.plainText("{\"success\": true, \"message\": \"Analysis completed successfully!\", \"redirect\": \"" + run.getUrl() + "ai-analysis/\"}");
            
        } catch (Exception e) {
            String errorMsg = escapeJson(e.getMessage());
            LOGGER.log(Level.WARNING, "AI Console Analyzer failed for build " + run.getFullDisplayName(), e);
            
            try {
                File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
                try (FileWriter fw = new FileWriter(errorFile, StandardCharsets.UTF_8)) {
                    fw.write("{\"error\": \"" + errorMsg + "\"}");
                }
                run.addAction(new AIAnalysisAction(run));
            } catch (IOException ioException) {
                LOGGER.log(Level.SEVERE, "Failed to save error information", ioException);
            }
            
            return HttpResponses.plainText("{\"success\": false, \"message\": \"AI Console Analyzer failed: " + errorMsg + "\"}");
        }
    }

    /**
     * Ручной запуск анализа (для обратной совместимости)
     */
    @RequirePOST
    public HttpResponse doAnalyze(StaplerRequest request) {
        if (run.isBuilding()) {
            return HttpResponses.error(400, "Build is still running. Wait for it to complete.");
        }

        AIConsoleAnalyzerConfiguration config = AIConsoleAnalyzerConfiguration.get();
        if (config == null || !config.isEnabled()) {
            return HttpResponses.error(400, "AI Console Analyzer is disabled. Please enable it in Manage Jenkins → Configure System.");
        }

        String provider = config.getProvider();
        String apiKey = config.getApiKey();
        String model = config.getModel();

        if (apiKey == null || apiKey.isEmpty()) {
            return HttpResponses.error(400, "API key is not configured. Please configure it in Manage Jenkins → Configure System.");
        }

        try {
            // Получаем консольный вывод
            String consoleOutput = getConsoleOutput(run);
            
            if (consoleOutput == null || consoleOutput.trim().isEmpty()) {
                return HttpResponses.error(400, "Console output is empty.");
            }

            // Запускаем анализ
            String ollamaUrl = config.getOllamaUrl();
            LLMClient client = new LLMClient(provider, apiKey, model, ollamaUrl);
            String result = client.analyze(consoleOutput);

            // Сохраняем результат
            File analysisFile = new File(run.getRootDir(), "ai_analysis.json");
            try (FileWriter fw = new FileWriter(analysisFile, StandardCharsets.UTF_8)) {
                fw.write(result);
            }

            // Удаляем старую ошибку, если была
            File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
            if (errorFile.exists()) {
                errorFile.delete();
            }

            // Добавляем Action для отображения результатов
            run.addAction(new AIAnalysisAction(run));

            return HttpResponses.redirectTo("ai-analysis");
            
        } catch (Exception e) {
            String errorMsg = "AI Console Analyzer failed: " + e.getMessage();
            LOGGER.log(Level.WARNING, "AI Console Analyzer failed for build " + run.getFullDisplayName(), e);
            
            try {
                File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
                try (FileWriter fw = new FileWriter(errorFile, StandardCharsets.UTF_8)) {
                    fw.write("{\"error\": \"" + escapeJson(e.getMessage()) + "\"}");
                }
                run.addAction(new AIAnalysisAction(run));
            } catch (IOException ioException) {
                LOGGER.log(Level.SEVERE, "Failed to save error information", ioException);
            }
            
            return HttpResponses.error(500, errorMsg);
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

