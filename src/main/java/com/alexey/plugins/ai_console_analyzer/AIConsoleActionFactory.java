package com.alexey.plugins.ai_console_analyzer;

import hudson.Extension;
import hudson.model.Run;
import jenkins.model.TransientActionFactory;

import java.util.Collection;
import java.util.Collections;

/**
 * Фабрика для автоматического добавления Action к каждому билду
 */
@Extension
public class AIConsoleActionFactory extends TransientActionFactory<Run<?,?>> {

    @Override
    public Class<Run<?,?>> type() {
        return (Class) Run.class;
    }

    @Override
    public Collection<? extends hudson.model.Action> createFor(Run<?, ?> target) {
        // Добавляем Action для ручного запуска анализа
        return Collections.singletonList(new AIConsoleAnalysisAction(target));
    }
}


