/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.sf.saxon.lib.ExtensionFunctionDefinition
 *  net.sf.saxon.s9api.Processor
 *  net.sf.saxon.s9api.QName
 *  net.sf.saxon.s9api.SaxonApiException
 *  net.sf.saxon.s9api.XQueryCompiler
 *  net.sf.saxon.s9api.XQueryEvaluator
 *  net.sf.saxon.s9api.XQueryExecutable
 *  net.sf.saxon.s9api.XdmValue
 */
package com.mulesoft.services.mfpa.xquery;

import com.mulesoft.services.mfpa.codereview.sax.XmlEnhancerWithLineNumbers;
import com.mulesoft.services.mfpa.utils.XmlUtils;
import net.sf.saxon.lib.ExtensionFunctionDefinition;
import net.sf.saxon.s9api.Processor;
import net.sf.saxon.s9api.QName;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.XQueryCompiler;
import net.sf.saxon.s9api.XQueryEvaluator;
import net.sf.saxon.s9api.XQueryExecutable;
import net.sf.saxon.s9api.XdmValue;

public class XQueryExecutor {
    public static XdmValue executeXQueryCode(String xQuery) throws SaxonApiException {
        Processor saxon = new Processor(false);
        XQueryCompiler compiler = saxon.newXQueryCompiler();
        XdmValue xdmValue = null;
        try {
            XQueryExecutable exec = compiler.compile(xQuery);
            XQueryEvaluator query1 = exec.load();
            xdmValue = query1.evaluate();
        }
        catch (SaxonApiException e) {
            System.out.println("MFPA==>Static errors detected in parsed XQuery");
            QName errorCode = e.getErrorCode();
            int lineNumber = e.getLineNumber();
            String message = e.getMessage();
            throw new RuntimeException(XmlUtils.format("<exception><errorCode>" + errorCode + "</errorCode><lineNumber>" + lineNumber + "</lineNumber><message>" + message + "</message></exception>"));
        }
        return xdmValue;
    }

    public static XdmValue executeXQuery(String xQuery) throws SaxonApiException {
        Processor saxon = new Processor(false);
        XQueryCompiler compiler = saxon.newXQueryCompiler();
        XQueryExecutable exec = compiler.compile(xQuery);
        XQueryEvaluator query1 = exec.load();
        return query1.evaluate();
    }

    public static XdmValue executeCodeReview(String XQuery) {
        Processor saxon = new Processor(false);
        saxon.registerExtensionFunction((ExtensionFunctionDefinition)new XmlEnhancerWithLineNumbers());
        XQueryCompiler compiler = saxon.newXQueryCompiler();
        XdmValue xdmValue = null;
        try {
            XQueryExecutable exec = compiler.compile(XQuery);
            XQueryEvaluator query1 = exec.load();
            xdmValue = query1.evaluate();
        }
        catch (SaxonApiException e) {
            System.out.println("MFPA==>Static errors detected in parsed XQuery");
            QName errorCode = e.getErrorCode();
            int lineNumber = e.getLineNumber();
            String message = e.getMessage();
            throw new RuntimeException(XmlUtils.format("<exception><errorCode>" + errorCode + "</errorCode><lineNumber>" + lineNumber + "</lineNumber><message>" + message + "</message> <parsedXQuery><![CDATA[ " + XQuery + "]]> </parsedXQuery> </exception>"));
        }
        return xdmValue;
    }

    public static XdmValue executeXQueryEditorCode(String xQuery) {
        Processor saxon = new Processor(false);
        saxon.registerExtensionFunction((ExtensionFunctionDefinition)new XmlEnhancerWithLineNumbers());
        XQueryCompiler compiler = saxon.newXQueryCompiler();
        XdmValue xdmValue = null;
        try {
            XQueryExecutable exec = compiler.compile(xQuery);
            XQueryEvaluator query1 = exec.load();
            xdmValue = query1.evaluate();
        }
        catch (SaxonApiException e) {
            System.out.println("MFPA==>Static errors detected in parsed XQuery");
            QName errorCode = e.getErrorCode();
            int lineNumber = e.getLineNumber();
            String message = e.getMessage();
            throw new RuntimeException(XmlUtils.format("<exception><errorCode>" + errorCode + "</errorCode><lineNumber>" + lineNumber + "</lineNumber><message><![CDATA[ " + message + "\n\n\n]]> </message></exception>"));
        }
        return xdmValue;
    }
}
