/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.xml.bind.JAXBContext
 *  javax.xml.bind.JAXBException
 *  javax.xml.bind.Unmarshaller
 *  net.sf.saxon.s9api.SaxonApiException
 *  org.json.JSONException
 *  org.json.XML
 */
package com.mulesoft.services.mfpa.service;

import com.mulesoft.services.mfpa.codereview.model.CodeReview;
import com.mulesoft.services.mfpa.codereview.model.MfpaCodeReviewRules;
import com.mulesoft.services.mfpa.codereview.model.Rule;
import com.mulesoft.services.mfpa.utils.FileUtils;
import com.mulesoft.services.mfpa.utils.URLReader;
import com.mulesoft.services.mfpa.utils.XmlUtils;
import com.mulesoft.services.mfpa.xquery.XQueryExecutor;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import net.sf.saxon.s9api.SaxonApiException;
import org.json.JSONException;
import org.json.XML;

public class MfpaCodeReviewService {
    public static void executeXMLSchemaRulesValidation(CodeReview codeReview) throws IOException, SaxonApiException {
        System.out.println("*************************** MFPA Code Review execution started ********************************");
        if (codeReview.getCodeReviewRulesPath().contains("xquery/codereview/mfpa-plugin-default-codereview-rules")) {
            System.out.println("******Code Review Rules path was not provided so loading MFPA plugin default Code Review Rules******");
        }
        System.out.println("MFPA==>Code Review directory path: " + codeReview.getCodeReviewDirectoryPath());
        System.out.println("MFPA==>Code Review rules path: " + codeReview.getCodeReviewRulesPath());
        String xquery = FileUtils.readFileFromClassPath("xquery/codereview/CodeReview_XMLRulesSchemaValidator.xquery");
        if (codeReview.getCodeReviewRulesPath().startsWith("https:") || codeReview.getCodeReviewRulesPath().startsWith("http:") || codeReview.getCodeReviewRulesPath().startsWith("jar:")) {
            xquery = xquery.replace("^replaceMfpaCodeReviewRulesUrl^", codeReview.getCodeReviewRulesPath());
        } else {
            String rulesPath = codeReview.getCodeReviewRulesPath().replace("file:", "");
            xquery = xquery.replace("^replaceMfpaCodeReviewRulesUrl^", "file:///" + rulesPath);
        }
        String xqueryExecResult = XQueryExecutor.executeXQueryCode(xquery).toString();
        codeReview.setError(xqueryExecResult);
        System.out.println("MFPA==>XML rules schema validation process completed");
    }

    public static MfpaCodeReviewRules parseXMLRulesToJavaObject(CodeReview codeReview) throws IOException, JAXBException {
        String xml = "";
        xml = codeReview.getCodeReviewRulesPath().startsWith("http:") || codeReview.getCodeReviewRulesPath().startsWith("https:") || codeReview.getCodeReviewRulesPath().startsWith("jar:") ? URLReader.readFileFromUrl(codeReview.getCodeReviewRulesPath()) : FileUtils.getContentOfFile(codeReview.getCodeReviewRulesPath());
        codeReview.setParsedXmlRules(xml);
        xml = xml.replace("<ruleLogic>", "<ruleLogic><![CDATA[");
        xml = xml.replace("</ruleLogic>", "]]></ruleLogic>");
        JAXBContext jaxbContext = JAXBContext.newInstance((Class[])new Class[]{MfpaCodeReviewRules.class});
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        StringReader reader = new StringReader(xml);
        return (MfpaCodeReviewRules)unmarshaller.unmarshal((Reader)reader);
    }

    public static void parseIndividualXQueryFromEachXMLRule(List<Rule> rules, CodeReview codeReview) throws IOException {
        HashMap<String, String> rulesMap = new HashMap<String, String>();
        for (Rule rule : rules) {
            Object replaceRuleName = "\n";
            Object ruleLogic = "";
            replaceRuleName = (String)replaceRuleName + " {$" + rule.getName() + "}\n";
            ruleLogic = (String)ruleLogic + rule.getRuleLogic().replace("<ruleResult", "<ruleResult severity=\"" + rule.getSeverity() + "\"");
            String xquery = FileUtils.readFileFromClassPath("xquery/codereview/CodeReview_CheckCompileTimeIssues.xquery");
            xquery = xquery.replace("^replaceXQueryRule^", (CharSequence)ruleLogic);
            xquery = xquery.replace("^replaceXQueryRuleName^", (CharSequence)replaceRuleName);
            xquery = xquery.replace("^replaceDirectoryPath^", codeReview.getCodeReviewDirectoryPath().replace("\\", "/").replace("file:", ""));
            rulesMap.put(rule.getName(), xquery);
        }
        codeReview.setParsedXQueryRules(rulesMap);
        System.out.println("MFPA==>XML Rules are transformed to XQueries");
    }

    public static void executeParsedXQueryLogicForEachRuleToCaptureCompileTimeIssues(CodeReview codeReview) {
        Map<String, String> parsedXQueryRulesMap = codeReview.getParsedXQueryRules();
        StringBuilder parsedXQueryErrorsList = new StringBuilder();
        for (Map.Entry<String, String> entry : parsedXQueryRulesMap.entrySet()) {
            try {
                XQueryExecutor.executeCodeReview(entry.getValue()).toString();
            }
            catch (Exception e) {
                parsedXQueryErrorsList.append(XmlUtils.format("<error><ruleName>" + entry.getKey() + "</ruleName><problem>" + e.toString() + "</problem></error>"));
            }
        }
        if (parsedXQueryErrorsList.toString() != null) {
            codeReview.setError(XmlUtils.format("<mfpaCodeReviewRulesXmlSchemaValidation><errors>" + parsedXQueryErrorsList.toString() + "</errors></mfpaCodeReviewRulesXmlSchemaValidation>"));
        }
    }

    public static void parseOneBigXQueryFromAllXmlRules(List<Rule> rules, CodeReview codeReview) throws IOException {
        Object replaceRuleNames = "\n";
        for (Rule rule : rules) {
            replaceRuleNames = (String)replaceRuleNames + " {$" + rule.getName() + "}\n";
        }
        Object rulesLogic = "";
        for (Rule rule : rules) {
            rulesLogic = (String)rulesLogic + rule.getRuleLogic().replace("<ruleResult", "<ruleResult severity=\"" + rule.getSeverity() + "\"");
        }
        String string4 = FileUtils.readFileFromClassPath("xquery/codereview/CodeReview_Main.xquery");
        string4 = string4.replace("^replaceXQueryRule^", (CharSequence)rulesLogic);
        string4 = string4.replace("^replaceXQueryRuleName^", (CharSequence)replaceRuleNames);
        string4 = string4.replace("^replaceDirectoryPath^", codeReview.getCodeReviewDirectoryPath().replace("\\", "/").replace("file:", ""));
        codeReview.setParsedXQuery(string4);
        System.out.println("MFPA==>parsed final XQuery with all XML Rules together");
    }

    public static void generateSummaryReportFromRulesResult(CodeReview codeReview, String rulesResultXmlStr) throws IOException, JSONException, SaxonApiException {
        String xquery = FileUtils.readFileFromClassPath("xquery/codereview/CodeReview_RulesResultSummary.xquery");
        xquery = xquery.replace("^replaceRulesResult^", rulesResultXmlStr);
        codeReview.setSummary(XML.toJSONObject((String)XQueryExecutor.executeXQuery(xquery).toString()).toString(4));
        System.out.println("*************************** MFPA Code Review execution completed ********************************");
    }

    public static CodeReview executeCodeReview(CodeReview codeReview) throws IOException, JSONException, SaxonApiException {
        try {
            MfpaCodeReviewService.executeXMLSchemaRulesValidation(codeReview);
            if (!codeReview.getError().contains("<error>")) {
                List<Rule> rules = MfpaCodeReviewService.parseXMLRulesToJavaObject(codeReview).getRule();
                MfpaCodeReviewService.parseIndividualXQueryFromEachXMLRule(rules, codeReview);
                MfpaCodeReviewService.executeParsedXQueryLogicForEachRuleToCaptureCompileTimeIssues(codeReview);
                if (!codeReview.getError().contains("<error>")) {
                    MfpaCodeReviewService.parseOneBigXQueryFromAllXmlRules(rules, codeReview);
                    String rulesResultXmlStr = XQueryExecutor.executeCodeReview(codeReview.getParsedXQuery()).toString();
                    codeReview.setReport(XML.toJSONObject((String)rulesResultXmlStr).toString(4));
                    rulesResultXmlStr = rulesResultXmlStr.replaceAll("(<suggestedFix>)[^>]*(</suggestedFix>)", "<suggestedFix></suggestedFix>");
                    MfpaCodeReviewService.generateSummaryReportFromRulesResult(codeReview, rulesResultXmlStr);
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            codeReview.setError(XmlUtils.format("<mfpaCodeReviewRulesXmlSchemaValidation><errors><error>" + e.getMessage() + "</error></errors></mfpaCodeReviewRulesXmlSchemaValidation>"));
        }
        return codeReview;
    }
}
