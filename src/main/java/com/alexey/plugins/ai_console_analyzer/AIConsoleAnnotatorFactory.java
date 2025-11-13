package com.alexey.plugins.ai_console_analyzer;

import hudson.Extension;
import hudson.MarkupText;
import hudson.console.ConsoleAnnotator;
import hudson.console.ConsoleAnnotatorFactory;
import hudson.model.Run;

/**
 * Добавляет сообщение в консольный вывод о доступности AI анализатора
 */
@Extension
public class AIConsoleAnnotatorFactory extends ConsoleAnnotatorFactory<Run<?,?>> {

    @Override
    public ConsoleAnnotator<Run<?,?>> newInstance(Run<?, ?> context) {
        return new ConsoleAnnotator<Run<?,?>>() {
            @Override
            public ConsoleAnnotator<Run<?,?>> annotate(Run<?, ?> context, MarkupText text) {
                return this;
            }
        };
    }
}

