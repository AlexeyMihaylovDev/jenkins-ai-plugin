package com.alexey.plugins.ai_console_analyzer;

import hudson.model.Action;
import hudson.model.Run;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Action для добавления вкладки "AI Analysis" на страницу билда
 */
public class AIAnalysisAction implements Action {
    private final Run<?, ?> run;

    public AIAnalysisAction(Run<?, ?> run) {
        this.run = run;
    }

    @Override
    public String getIconFileName() {
        return "/plugin/ai-console-analyzer/images/ai-icon.svg";
    }

    @Override
    public String getDisplayName() {
        return "AI Analysis";
    }

    @Override
    public String getUrlName() {
        return "ai-analysis";
    }

    public Run<?, ?> getRun() {
        return run;
    }

    /**
     * Получить результат анализа в виде JSON строки
     */
    public String getAnalysis() throws IOException {
        File analysisFile = new File(run.getRootDir(), "ai_analysis.json");
        File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");

        if (errorFile.exists()) {
            return new String(Files.readAllBytes(errorFile.toPath()), StandardCharsets.UTF_8);
        }

        if (analysisFile.exists()) {
            return new String(Files.readAllBytes(analysisFile.toPath()), StandardCharsets.UTF_8);
        }

        return "{\"message\": \"Analysis not available yet. Please wait for the build to complete.\"}";
    }
    
    /**
     * Получить результат анализа как JSON строку, экранированную для JavaScript
     */
    public String getAnalysisJson() throws IOException {
        String analysis = getAnalysis();
        // Экранируем для безопасного использования в JavaScript
        return analysis.replace("\\", "\\\\")
                      .replace("'", "\\'")
                      .replace("\n", "\\n")
                      .replace("\r", "\\r")
                      .replace("\"", "\\\"");
    }

    /**
     * Проверить, существует ли анализ
     */
    public boolean hasAnalysis() {
        File analysisFile = new File(run.getRootDir(), "ai_analysis.json");
        File errorFile = new File(run.getRootDir(), "ai_analysis_error.json");
        return analysisFile.exists() || errorFile.exists();
    }
}


