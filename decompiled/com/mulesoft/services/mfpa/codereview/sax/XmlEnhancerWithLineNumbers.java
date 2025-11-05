/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.sf.saxon.expr.XPathContext
 *  net.sf.saxon.lib.ExtensionFunctionCall
 *  net.sf.saxon.lib.ExtensionFunctionDefinition
 *  net.sf.saxon.om.Sequence
 *  net.sf.saxon.om.StructuredQName
 *  net.sf.saxon.trans.XPathException
 *  net.sf.saxon.value.SequenceType
 *  net.sf.saxon.value.StringValue
 */
package com.mulesoft.services.mfpa.codereview.sax;

import com.mulesoft.services.mfpa.codereview.sax.XmlEnhancer;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.xml.transform.TransformerException;
import net.sf.saxon.expr.XPathContext;
import net.sf.saxon.lib.ExtensionFunctionCall;
import net.sf.saxon.lib.ExtensionFunctionDefinition;
import net.sf.saxon.om.Sequence;
import net.sf.saxon.om.StructuredQName;
import net.sf.saxon.trans.XPathException;
import net.sf.saxon.value.SequenceType;
import net.sf.saxon.value.StringValue;
import org.xml.sax.SAXException;

public class XmlEnhancerWithLineNumbers
extends ExtensionFunctionDefinition {
    public StructuredQName getFunctionQName() {
        return new StructuredQName("mfpa", "http://mfpa.mulesoft.com/saxon-extension", "enhanceWithLineNumbers");
    }

    public SequenceType[] getArgumentTypes() {
        return new SequenceType[]{SequenceType.SINGLE_STRING};
    }

    public SequenceType getResultType(SequenceType[] suppliedArgumentTypes) {
        return SequenceType.SINGLE_STRING;
    }

    public ExtensionFunctionCall makeCallExpression() {
        return new ExtensionFunctionCall(){
            String filePath = "";
            String result = "";

            public Sequence call(XPathContext context, Sequence[] arguments) throws XPathException {
                this.filePath = ((StringValue)arguments[0]).getStringValue();
                try {
                    this.result = XmlEnhancer.getXmlEnhancedWithLineNumbers(this.filePath.replace("file:", ""));
                }
                catch (FileNotFoundException | TransformerException | SAXException e) {
                    e.printStackTrace();
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
                return StringValue.makeStringValue((CharSequence)this.result);
            }
        };
    }
}
