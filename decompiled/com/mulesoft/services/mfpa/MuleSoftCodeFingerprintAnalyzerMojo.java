/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.inject.Inject
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.maven.plugin.AbstractMojo
 *  org.apache.maven.plugin.MojoExecutionException
 *  org.apache.maven.plugin.MojoFailureException
 *  org.apache.maven.plugins.annotations.LifecyclePhase
 *  org.apache.maven.plugins.annotations.Mojo
 *  org.apache.maven.plugins.annotations.Parameter
 *  org.apache.maven.project.MavenProject
 */
package com.mulesoft.services.mfpa;

import com.mulesoft.services.mfpa.codereview.CodeReviewExecutor;
import com.mulesoft.services.mfpa.utils.FileUtils;
import javax.inject.Inject;
import org.apache.commons.lang3.StringUtils;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

@Mojo(name="mfpa-reports", defaultPhase=LifecyclePhase.PACKAGE)
public class MuleSoftCodeFingerprintAnalyzerMojo
extends AbstractMojo {
    @Parameter(defaultValue="${project}", required=true)
    private MavenProject project;
    @Parameter(property="codeReview", defaultValue="false")
    private boolean codeReview;
    @Parameter(property="codeReviewRulesPath")
    private String codeReviewRulesPath;
    @Parameter(property="codeReviewConsoleOutput", defaultValue="CRITICAL,WARNING")
    private String codeReviewConsoleOutput;
    @Inject
    private CodeReviewExecutor codeReviewExecutor;

    public void execute() throws MojoExecutionException, MojoFailureException {
        try {
            if (this.codeReview) {
                if (!(StringUtils.isBlank((CharSequence)this.codeReviewConsoleOutput) || this.codeReviewConsoleOutput.equals("CRITICAL") || this.codeReviewConsoleOutput.equals("CRITICAL") || this.codeReviewConsoleOutput.equals("CRITICAL,WARNING"))) {
                    throw new MojoExecutionException("Allowed values for codeReviewRulesConsoleOutput are CRITICAL or WARNING or CRITICAL,WARNING or do not set the property");
                }
                if (StringUtils.isBlank((CharSequence)this.codeReviewRulesPath)) {
                    this.codeReviewExecutor.generateCodeReview(this.project, FileUtils.getAbsolutePathOfFileFromClassPath("xquery/codereview/mfpa-plugin-default-codereview-rules.xml").toString(), this.codeReviewConsoleOutput);
                } else {
                    this.codeReviewExecutor.generateCodeReview(this.project, this.codeReviewRulesPath, this.codeReviewConsoleOutput);
                }
            } else {
                this.getLog().info((CharSequence)"MFPA plugin CodeReview flag is false..skipping MFPA Code Review");
            }
        }
        catch (Exception e) {
            throw new MojoExecutionException(e.getMessage());
        }
    }
}
