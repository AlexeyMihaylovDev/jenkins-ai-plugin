package com.alexey.plugins.ai_console_analyzer;

import hudson.Extension;
import hudson.model.RootAction;
import jenkins.model.Jenkins;
import org.kohsuke.stapler.StaplerRequest;
import org.kohsuke.stapler.StaplerResponse;
import org.kohsuke.stapler.verb.POST;

import javax.servlet.ServletException;
import java.io.IOException;

/**
 * RootAction для добавления пункта меню в Manage Jenkins
 */
@Extension
public class AIConsoleAnalyzerRootAction implements RootAction {

    @Override
    public String getIconFileName() {
        return "/plugin/ai-console-analyzer/images/ai-icon.svg";
    }

    @Override
    public String getDisplayName() {
        return "AI Console Analyzer Settings";
    }

    @Override
    public String getUrlName() {
        return "ai-console-analyzer-settings";
    }

    public AIConsoleAnalyzerConfiguration getConfiguration() {
        return AIConsoleAnalyzerConfiguration.get();
    }

    @POST
    public void doConfigure(StaplerRequest req, StaplerResponse rsp) throws IOException, ServletException {
        Jenkins.get().checkPermission(Jenkins.ADMINISTER);
        AIConsoleAnalyzerConfiguration config = AIConsoleAnalyzerConfiguration.get();
        if (config != null) {
            net.sf.json.JSONObject json = req.getSubmittedForm();
            config.configure(req, json);
        }
        rsp.sendRedirect(".");
    }
}

