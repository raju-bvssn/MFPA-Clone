/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.xml.bind.JAXBException
 *  net.sf.saxon.s9api.SaxonApiException
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mulesoft.services.mfpaweb.controller;

import com.mulesoft.services.mfpa.codeoverview.model.CodeOverview;
import com.mulesoft.services.mfpa.codereview.model.CodeReview;
import com.mulesoft.services.mfpa.service.MfpaService;
import com.mulesoft.services.mfpa.utils.FileUtils;
import com.mulesoft.services.mfpa.xquery.XQueryExecutor;
import java.io.IOException;
import javax.xml.bind.JAXBException;
import net.sf.saxon.s9api.SaxonApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins={"*"})
public class MfpaRestController {
    @Autowired
    private MfpaService mfpaService;

    @GetMapping(value={"/mfpaservice/codeoverview"}, produces={"application/json"})
    public CodeOverview getCodeoverview(@RequestParam String codeOverviewDirectoryPath) throws IOException {
        return this.mfpaService.generateCodeOverview(codeOverviewDirectoryPath);
    }

    @GetMapping(value={"/mfpaservice/codereview"}, produces={"application/json"})
    public CodeReview executeCodeReview(@RequestParam String codeReviewDirectoryPath, @RequestParam String codeReviewRulesPath) throws IOException, JAXBException, SaxonApiException {
        return this.mfpaService.generateCodeReview(codeReviewDirectoryPath, codeReviewRulesPath);
    }

    @PostMapping(value={"/mfpaservice/xqueryEditor"}, produces={"application/xml"})
    public String executeXQuery(@RequestBody String xqueryString) throws IOException {
        try {
            xqueryString = XQueryExecutor.executeXQueryEditorCode(xqueryString).toString();
        }
        catch (Exception e) {
            xqueryString = e.getMessage();
        }
        return xqueryString;
    }

    @GetMapping(value={"/mfpaservice/muleXmlFileContent"}, produces={"application/xml"})
    public String muleCodeXmlDisplay(@RequestParam String xmlFilePath) throws IOException {
        return FileUtils.getContentOfFile(xmlFilePath);
    }
}
