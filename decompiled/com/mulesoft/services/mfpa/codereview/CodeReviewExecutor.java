/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.inject.Inject
 *  javax.inject.Named
 *  javax.inject.Singleton
 *  javax.xml.bind.JAXBException
 *  net.sf.saxon.s9api.SaxonApiException
 *  org.apache.maven.project.MavenProject
 *  org.json.JSONArray
 *  org.json.JSONObject
 */
package com.mulesoft.services.mfpa.codereview;

import com.mulesoft.services.mfpa.codereview.model.CodeReview;
import com.mulesoft.services.mfpa.service.MfpaService;
import com.mulesoft.services.mfpa.utils.FileUtils;
import java.io.File;
import java.io.IOException;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.xml.bind.JAXBException;
import net.sf.saxon.s9api.SaxonApiException;
import org.apache.maven.project.MavenProject;
import org.json.JSONArray;
import org.json.JSONObject;

@Named
@Singleton
public class CodeReviewExecutor {
    @Inject
    MfpaService mfpaService;
    private static final String CODE_REVIEW = "^codeReviewResult.json^";
    private static final String CODE_REVIEW_SUMMARY = "^codeReviewSummary.json^";
    private static final String MULE_APP_NAME = "^muleAppName^";
    private static final String MULE_APP_POM_VERSION = "^muleAppPomVersion^";
    private static final String MULE_APP_GROUP_ID = "^muleAppGroupId^";
    private static final String MULE_APP_ARTIFACT_ID = "^muleAppArtifactId^";
    private static final String CODE_REVIEW_RULES_PATH = "^codeReviewRulesPath^";
    private static final String CODE_REVIEW_REPORTS_BASE_PATH = File.separator + "target" + File.separator + "mfpa-reports" + File.separator + "codereview";
    private static final String CODE_REVIEW_REPORTS_BASE_PATH_JS = File.separator + "target" + File.separator + "mfpa-reports" + File.separator + "codereview" + File.separator + "js";
    private static final String CODE_REVIEW_REPORTS_BASE_PATH_CSS = File.separator + "target" + File.separator + "mfpa-reports" + File.separator + "codereview" + File.separator + "css";
    private static final String CODE_REVIEW_REPORTS_BASE_PATH_IMAGES = File.separator + "target" + File.separator + "mfpa-reports" + File.separator + "codereview" + File.separator + "images";

    public void generateCodeReview(MavenProject project, String mfpaCodeReviewRulesPath, String codeReviewConsoleOutput) throws IOException, JAXBException, SaxonApiException {
        String muleAppRootDirectory = project.getBasedir().toString();
        String muleAppArtifactId = project.getArtifactId();
        String muleAppGroupId = project.getGroupId();
        String muleAppPomVersion = project.getVersion();
        String muleAppName = project.getName();
        CodeReview codeReview = this.mfpaService.generateCodeReview(muleAppRootDirectory, mfpaCodeReviewRulesPath);
        if (codeReview.getError().contains("<error>")) {
            throw new RuntimeException(codeReview.getError());
        }
        this.writeCodeReviewJsonReport(muleAppRootDirectory, codeReview.getReport());
        this.writeCodeReviewHtmlReport(muleAppRootDirectory, codeReview.getReport(), codeReview.getSummary(), muleAppName, muleAppPomVersion, muleAppGroupId, muleAppArtifactId, mfpaCodeReviewRulesPath);
        this.writeOutputToConsole(codeReviewConsoleOutput, codeReview);
        if (codeReview.getReport().toUpperCase().contains("CRITICAL")) {
            throw new RuntimeException("Some Rules with SEVERITY = CRITICAL caused the build to fail, Please check the console or target/mfpa-reports folder for results/detailed reports and fix those failed rules for a Successful build..");
        }
    }

    private void writeOutputToConsole(String codeReviewConsoleOutput, CodeReview codeReview) {
        if (!codeReview.getReport().equals("{\"mfpaCodeReviewResult\": \"\"}")) {
            Object ruleResult;
            JSONObject jsonObject = new JSONObject(codeReview.getReport());
            Object mfpaCodeReviewResult = jsonObject.get("mfpaCodeReviewResult");
            if (mfpaCodeReviewResult != null && (ruleResult = ((JSONObject)mfpaCodeReviewResult).get("ruleResult")) != null) {
                if (ruleResult instanceof JSONArray) {
                    JSONArray keys = (JSONArray)ruleResult;
                    if (codeReviewConsoleOutput.contains("CRITICAL")) {
                        System.out.println("=====================================Failed Rules with Severity =\"CRITICAL\" start=============================================================");
                        for (Object obj : keys) {
                            if (!((JSONObject)obj).get("severity").equals("CRITICAL")) continue;
                            System.out.println("==============================================================================================================================================");
                            System.out.println("Rule Name      :     " + ((JSONObject)obj).get("ruleName"));
                            System.out.println("File Name      :     " + ((JSONObject)obj).get("muleFileName"));
                            System.out.println("Line & Column  :     " + ((JSONObject)obj).get("lineAndColumnNumber"));
                            System.out.println("Severity       :     " + ((JSONObject)obj).get("severity"));
                            System.out.println("Suggested Fix  :     " + ((JSONObject)obj).get("suggestedFix"));
                        }
                        System.out.println("=====================================Failed Rules with Severity =\"CRITICAL\" end=============================================================");
                    }
                    if (codeReviewConsoleOutput.contains("WARNING")) {
                        System.out.println("=====================================Failed Rules with Severity =\"WARNING\" start=============================================================");
                        for (Object obj : keys) {
                            if (!((JSONObject)obj).get("severity").equals("WARNING")) continue;
                            System.out.println("==============================================================================================================================================");
                            System.out.println("Rule Name      :     " + ((JSONObject)obj).get("ruleName"));
                            System.out.println("File Name      :     " + ((JSONObject)obj).get("muleFileName"));
                            System.out.println("Line & Column  :     " + ((JSONObject)obj).get("lineAndColumnNumber"));
                            System.out.println("Severity       :     " + ((JSONObject)obj).get("severity"));
                            System.out.println("Suggested Fix  :     " + ((JSONObject)obj).get("suggestedFix"));
                        }
                        System.out.println("=====================================Failed Rules with Severity =\"WARNING\" end=============================================================");
                    }
                } else {
                    if (codeReviewConsoleOutput.contains("CRITICAL")) {
                        System.out.println("=====================================Failed Rules with Severity =\"CRITICAL\" start=============================================================");
                        if (((JSONObject)ruleResult).get("severity").equals("CRITICAL")) {
                            System.out.println("==============================================================================================================================================");
                            System.out.println("Rule Name      :     " + ((JSONObject)ruleResult).get("ruleName"));
                            System.out.println("File Name      :     " + ((JSONObject)ruleResult).get("muleFileName"));
                            System.out.println("Line & Column  :     " + ((JSONObject)ruleResult).get("lineAndColumnNumber"));
                            System.out.println("Severity       :     " + ((JSONObject)ruleResult).get("severity"));
                            System.out.println("Suggested Fix  :     " + ((JSONObject)ruleResult).get("suggestedFix"));
                        }
                        System.out.println("=====================================Failed Rules with Severity =\"CRITICAL\" end=============================================================");
                    }
                    if (codeReviewConsoleOutput.contains("WARNING")) {
                        System.out.println("=====================================Failed Rules with Severity =\"WARNING\" start=============================================================");
                        if (((JSONObject)ruleResult).get("severity").equals("WARNING")) {
                            System.out.println("==============================================================================================================================================");
                            System.out.println("Rule Name      :     " + ((JSONObject)ruleResult).get("ruleName"));
                            System.out.println("File Name      :     " + ((JSONObject)ruleResult).get("muleFileName"));
                            System.out.println("Line & Column  :     " + ((JSONObject)ruleResult).get("lineAndColumnNumber"));
                            System.out.println("Severity       :     " + ((JSONObject)ruleResult).get("severity"));
                            System.out.println("Suggested Fix  :     " + ((JSONObject)ruleResult).get("suggestedFix"));
                        }
                        System.out.println("=====================================Failed Rules with Severity =\"WARNING\" end=============================================================");
                    }
                }
                System.out.println("=====Detailed MFPA Code Review HTML and JSON Reports are available at \n" + codeReview.getCodeReviewDirectoryPath() + "/target/mfpa-reports/codereview/codereview.html\n" + codeReview.getCodeReviewDirectoryPath() + "/target/mfpa-reports/codereview/codereview.json");
            }
        } else {
            System.out.println("====================MFPA==> Code Review completed successfully with no failed rules====================");
        }
    }

    private void writeCodeReviewJsonReport(String muleAppRootDirectory, String codeReviewJson) throws IOException {
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH + File.separator + "codereview.json", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH, codeReviewJson);
    }

    private void writeCodeReviewHtmlReport(String muleAppRootDirectory, String codeReviewJson, String codeReviewSummary, String muleAppName, String muleAppPomVersion, String muleAppGroupId, String muleAppArtifactId, String mfpaCodeReviewRulesPath) throws IOException {
        String htmlFileContent = FileUtils.readFileFromClassPath("templates/codereview/codereview.html");
        htmlFileContent = htmlFileContent.replace(CODE_REVIEW, codeReviewJson);
        htmlFileContent = htmlFileContent.replace(CODE_REVIEW_SUMMARY, codeReviewSummary);
        htmlFileContent = htmlFileContent.replace(MULE_APP_NAME, muleAppName);
        htmlFileContent = htmlFileContent.replace(MULE_APP_GROUP_ID, muleAppGroupId);
        htmlFileContent = htmlFileContent.replace(MULE_APP_ARTIFACT_ID, muleAppArtifactId);
        htmlFileContent = htmlFileContent.replace(MULE_APP_POM_VERSION, muleAppPomVersion);
        htmlFileContent = htmlFileContent.replace(CODE_REVIEW_RULES_PATH, mfpaCodeReviewRulesPath);
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH + File.separator + "codereview.html", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH, htmlFileContent);
        this.writeCSSFiles(muleAppRootDirectory);
        this.writeJavascriptFiles(muleAppRootDirectory);
        this.writeImages(muleAppRootDirectory);
    }

    private void writeCSSFiles(String muleAppRootDirectory) throws IOException {
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS + File.separator + "custom.css", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS, FileUtils.readFileFromClassPath("templates/codereview/css/custom.css"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS + File.separator + "bootstrap.min.css", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS, FileUtils.readFileFromClassPath("templates/codereview/css/bootstrap.min.css"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS + File.separator + "buttons.dataTables.min.css", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS, FileUtils.readFileFromClassPath("templates/codereview/css/buttons.dataTables.min.css"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS + File.separator + "jquery.dataTables.min.css", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS, FileUtils.readFileFromClassPath("templates/codereview/css/jquery.dataTables.min.css"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS + File.separator + "font-awesome.min.css", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_CSS, FileUtils.readFileFromClassPath("templates/codereview/css/font-awesome.min.css"));
    }

    private void writeJavascriptFiles(String muleAppRootDirectory) throws IOException {
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "custom.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/custom.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "bootstrap.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/bootstrap.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "buttons.html5.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/buttons.html5.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "dataTables.buttons.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/dataTables.buttons.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "jquery-3.3.1.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS, FileUtils.readFileFromClassPath("templates/codereview/js/jquery-3.3.1.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "jquery.dataTables.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/jquery.dataTables.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "jquery.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/jquery.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "jszip.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/jszip.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "popper.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/popper.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "vfs_fonts.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/vfs_fonts.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "pdfmake.min.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "js", FileUtils.readFileFromClassPath("templates/codereview/js/pdfmake.min.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "charts" + File.separator + "Chart.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "charts", FileUtils.readFileFromClassPath("templates/codereview/js/charts/Chart.js"));
        FileUtils.writeFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "charts" + File.separator + "chartjs-plugin-datalabels.js", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_JS + File.separator + "charts", FileUtils.readFileFromClassPath("templates/codereview/js/charts/chartjs-plugin-datalabels.js"));
    }

    private void writeImages(String muleAppRootDirectory) throws IOException {
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "mulesoftcover.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/mulesoftcover.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "only_mulesoft_icon.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/only_mulesoft_icon.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "favicon.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/favicon.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "sort_asc.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/sort_asc.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "sort_desc.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/sort_desc.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "sort_both.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/sort_both.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "sort_desc_disabled.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/sort_desc_disabled.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "sort_asc_disabled.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/sort_asc_disabled.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "details_close.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/details_close.png"));
        FileUtils.writeImageFile(muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES + File.separator + "details_open.png", muleAppRootDirectory + CODE_REVIEW_REPORTS_BASE_PATH_IMAGES, "png", FileUtils.readImageFromClassPath("templates/codereview/images/details_open.png"));
    }
}
