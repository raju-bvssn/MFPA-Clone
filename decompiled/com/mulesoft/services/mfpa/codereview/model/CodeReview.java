/*
 * Decompiled with CFR 0.152.
 */
package com.mulesoft.services.mfpa.codereview.model;

import java.util.Map;

public class CodeReview {
    private String error;
    private String report;
    private String summary;
    private String codeReviewDirectoryPath;
    private String codeReviewRulesPath;
    private String parsedXmlRules;
    private String parsedXQuery;
    private Map<String, String> parsedXQueryRules;
    private String parsedXQueryErrors;

    public String getError() {
        return this.error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getParsedXmlRules() {
        return this.parsedXmlRules;
    }

    public void setParsedXmlRules(String parsedXmlRules) {
        this.parsedXmlRules = parsedXmlRules;
    }

    public String getParsedXQuery() {
        return this.parsedXQuery;
    }

    public void setParsedXQuery(String parsedXQuery) {
        this.parsedXQuery = parsedXQuery;
    }

    public String getCodeReviewDirectoryPath() {
        return this.codeReviewDirectoryPath;
    }

    public void setCodeReviewDirectoryPath(String codeReviewDirectoryPath) {
        this.codeReviewDirectoryPath = codeReviewDirectoryPath;
    }

    public String getCodeReviewRulesPath() {
        return this.codeReviewRulesPath;
    }

    public void setCodeReviewRulesPath(String codeReviewRulesPath) {
        this.codeReviewRulesPath = codeReviewRulesPath;
    }

    public String getReport() {
        return this.report;
    }

    public void setReport(String report) {
        this.report = report;
    }

    public String getSummary() {
        return this.summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Map<String, String> getParsedXQueryRules() {
        return this.parsedXQueryRules;
    }

    public void setParsedXQueryRules(Map<String, String> parsedXQueryRules) {
        this.parsedXQueryRules = parsedXQueryRules;
    }

    public String getParsedXQueryErrors() {
        return this.parsedXQueryErrors;
    }

    public void setParsedXQueryErrors(String parsedXQueryErrors) {
        this.parsedXQueryErrors = parsedXQueryErrors;
    }
}
