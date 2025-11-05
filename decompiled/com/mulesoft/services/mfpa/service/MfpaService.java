/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.inject.Named
 *  javax.inject.Singleton
 *  javax.xml.bind.JAXBException
 *  net.sf.saxon.s9api.SaxonApiException
 */
package com.mulesoft.services.mfpa.service;

import com.mulesoft.services.mfpa.codereview.model.CodeReview;
import com.mulesoft.services.mfpa.service.MfpaCodeReviewService;
import java.io.IOException;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.xml.bind.JAXBException;
import net.sf.saxon.s9api.SaxonApiException;

@Named
@Singleton
public class MfpaService {
    public CodeReview generateCodeReview(String codeReviewDirectoryPath, String codeReviewRulesPath) throws IOException, JAXBException, SaxonApiException {
        CodeReview codeReview = new CodeReview();
        codeReview.setCodeReviewRulesPath(codeReviewRulesPath);
        codeReview.setCodeReviewDirectoryPath(codeReviewDirectoryPath);
        return MfpaCodeReviewService.executeCodeReview(codeReview);
    }
}
