# Decompiled Files Index

## 📁 All Decompiled Java Source Files

### Maven Plugin Classes

#### Core Plugin
- **`decompiled/com/mulesoft/services/mfpa/MuleSoftCodeFingerprintAnalyzerMojo.java`**
  - Maven Mojo entry point
  - Annotations: `@Mojo(name="mfpa-reports")`
  - Configuration parameters: codeReview, codeReviewRulesPath, codeReviewConsoleOutput
  - Lifecycle: PACKAGE phase

#### Code Review Components
- **`decompiled/com/mulesoft/services/mfpa/codereview/CodeReviewExecutor.java`**
  - Orchestrates code review process
  - Generates JSON and HTML reports
  - Writes console output
  - Handles severity filtering (CRITICAL, WARNING)

- **`decompiled/com/mulesoft/services/mfpa/codereview/model/CodeReview.java`**
  - Data model for analysis results
  - Properties: error, report, summary, codeReviewDirectoryPath, codeReviewRulesPath
  - Holds parsed XQuery rules

- **`decompiled/com/mulesoft/services/mfpa/codereview/sax/XmlEnhancerWithLineNumbers.java`**
  - Saxon extension function
  - Function QName: `mfpa:enhanceWithLineNumbers`
  - Namespace: `http://mfpa.mulesoft.com/saxon-extension`
  - Uses SAX parser to add line/column numbers to XML

#### Service Layer
- **`decompiled/com/mulesoft/services/mfpa/service/MfpaService.java`**
  - Service facade
  - Entry point for code review generation
  - Annotations: `@Named`, `@Singleton`

- **`decompiled/com/mulesoft/services/mfpa/service/MfpaCodeReviewService.java`**
  - Core analysis engine
  - Methods:
    - `executeXMLSchemaRulesValidation()` - Validates rule XML
    - `parseXMLRulesToJavaObject()` - JAXB unmarshalling
    - `parseIndividualXQueryFromEachXMLRule()` - Transforms rules to XQuery
    - `executeParsedXQueryLogicForEachRuleToCaptureCompileTimeIssues()` - Pre-validation
    - `parseOneBigXQueryFromAllXmlRules()` - Combines all rules
    - `generateSummaryReportFromRulesResult()` - Creates summary
    - `executeCodeReview()` - Main orchestration method

#### XQuery Processing
- **`decompiled/com/mulesoft/services/mfpa/xquery/XQueryExecutor.java`**
  - Saxon-HE XQuery processor wrapper
  - Methods:
    - `executeXQueryCode()` - Standard execution with error handling
    - `executeXQuery()` - Simple execution
    - `executeCodeReview()` - Execution with extension functions
    - `executeXQueryEditorCode()` - For web editor

---

### Web Application Classes

#### Spring Boot Application
- **`decompiled/com/mulesoft/services/mfpaweb/MfpaWebApplication.java`**
  - Spring Boot main class
  - Annotations: `@Controller`, `@SpringBootApplication`
  - Component scan: `com.mulesoft.services`
  - Error handling implementation

#### REST Controllers
- **`decompiled/com/mulesoft/services/mfpaweb/controller/MfpaRestController.java`**
  - REST API endpoints
  - Annotations: `@RestController`, `@CrossOrigin(origins={"*"})`
  - Endpoints:
    - `GET /mfpaservice/codeoverview` - Generate code overview
    - `GET /mfpaservice/codereview` - Execute code review
    - `POST /mfpaservice/xqueryEditor` - Test XQuery code
    - `GET /mfpaservice/muleXmlFileContent` - Display XML file

---

## 📜 XQuery Template Files

Located in: `extracted_jar/xquery/codereview/`

- **`CodeReview_Main.xquery`**
  - Main analysis template
  - Scans for Mule XML files
  - Enhances XML with line numbers
  - Adds metadata attributes
  - Executes all rules

- **`CodeReview_XMLRulesSchemaValidator.xquery`**
  - Validates rule XML structure
  - Checks required attributes
  - Validates rule naming conventions
  - Ensures proper ruleResult structure

- **`CodeReview_CheckCompileTimeIssues.xquery`**
  - Template for individual rule compilation
  - Used to test each rule separately
  - Catches syntax errors early

- **`CodeReview_RulesResultSummary.xquery`**
  - Generates summary statistics
  - Counts violations by severity
  - Groups by rule name and file

---

## 🔧 Utility Classes

While not explicitly decompiled in this session, the following utility classes exist:

### In JAR/WAR
- `com.mulesoft.services.mfpa.utils.FileUtils` - File I/O operations
- `com.mulesoft.services.mfpa.utils.XmlUtils` - XML formatting
- `com.mulesoft.services.mfpa.utils.JSONUtils` - JSON operations
- `com.mulesoft.services.mfpa.utils.URLReader` - Remote file reading
- `com.mulesoft.services.mfpa.utils.CommandLineTable` - Console formatting

### Model Classes
- `com.mulesoft.services.mfpa.codereview.model.Report` - Report model
- `com.mulesoft.services.mfpa.codereview.model.Rule` - Rule model
- `com.mulesoft.services.mfpa.codereview.model.Severity` - Severity enum
- `com.mulesoft.services.mfpa.codereview.model.MfpaCodeReviewRules` - Rules container
- `com.mulesoft.services.mfpa.codeoverview.model.CodeOverview` - Overview model

### SAX Handlers
- `com.mulesoft.services.mfpa.codereview.sax.LocationFilter` - SAX filter
- `com.mulesoft.services.mfpa.codereview.sax.XmlEnhancer` - Base enhancer

---

## 📋 Configuration Files

- **`mfpa-plugin-default-codereview-rules.xml`**
  - 26 default rules
  - Located in root and inside JAR
  - XML format with embedded XQuery

---

## 🎨 Web UI Resources

Located in: `extracted_jar/templates/codereview/`

### HTML Templates
- `codereview.html` - Main report template

### CSS Files
- `css/bootstrap.min.css` - Bootstrap framework
- `css/jquery.dataTables.min.css` - DataTables styling
- `css/buttons.dataTables.min.css` - DataTables buttons
- `css/font-awesome.min.css` - Icon fonts
- `css/custom.css` - Custom styles

### JavaScript Files
- `js/jquery-3.3.1.js` - jQuery library
- `js/bootstrap.min.js` - Bootstrap JS
- `js/jquery.dataTables.min.js` - DataTables plugin
- `js/dataTables.buttons.min.js` - DataTables buttons
- `js/buttons.html5.min.js` - HTML5 export
- `js/jszip.min.js` - ZIP generation
- `js/pdfmake.min.js` - PDF generation
- `js/vfs_fonts.js` - Virtual fonts for PDF
- `js/popper.min.js` - Tooltip positioning
- `js/custom.js` - Custom JavaScript
- `js/charts/Chart.js` - Chart.js library
- `js/charts/chartjs-plugin-datalabels.js` - Chart labels

### Images
- `images/mulesoftcover.png` - Cover image
- `images/only_mulesoft_icon.png` - Icon
- `images/only_mulesoft_blue_icon.png` - Blue icon
- `images/mulesoft_blue_logo.svg` - SVG logo
- `images/favicon.png` - Favicon
- `images/sort_asc.png` - Sort ascending
- `images/sort_desc.png` - Sort descending
- `images/sort_both.png` - Sortable indicator
- `images/sort_asc_disabled.png` - Disabled ascending
- `images/sort_desc_disabled.png` - Disabled descending
- `images/details_open.png` - Expand icon
- `images/details_close.png` - Collapse icon
- `images/expanded.gif` - Animation

---

## 🔍 Quick File Navigation

### For Understanding Core Logic
1. Start with: `MuleSoftCodeFingerprintAnalyzerMojo.java`
2. Then read: `CodeReviewExecutor.java`
3. Deep dive: `MfpaCodeReviewService.java`
4. XQuery integration: `XQueryExecutor.java`
5. Extension function: `XmlEnhancerWithLineNumbers.java`

### For Understanding XQuery Processing
1. Start with: `CodeReview_Main.xquery`
2. Then read: Default rules in `mfpa-plugin-default-codereview-rules.xml`
3. Validation: `CodeReview_XMLRulesSchemaValidator.xquery`
4. Summary: `CodeReview_RulesResultSummary.xquery`

### For Understanding Web Interface
1. Start with: `MfpaWebApplication.java`
2. API: `MfpaRestController.java`
3. Frontend: `templates/codereview/codereview.html`

---

## 📊 File Statistics

### Decompiled Java Files: 9
- Maven Plugin: 7 classes
- Web Application: 2 classes

### XQuery Files: 4
- Templates for analysis workflow

### Rule Definitions: 26 rules
- In `mfpa-plugin-default-codereview-rules.xml`

### Web Resources: 30+ files
- HTML, CSS, JavaScript, Images

---

## 🎯 Class Relationships

```
MuleSoftCodeFingerprintAnalyzerMojo
    ↓ (injects)
CodeReviewExecutor
    ↓ (uses)
MfpaService
    ↓ (delegates to)
MfpaCodeReviewService
    ↓ (uses)
XQueryExecutor ←→ XmlEnhancerWithLineNumbers
    ↓ (processes)
CodeReview (model)
```

---

## 📝 Notes

- All files decompiled with **CFR 0.152**
- Source paths maintained in decompiled structure
- Some dependencies not loaded (shown in comments)
- XQuery files extracted verbatim (not decompiled)

---

## 🔗 Related Documentation

- [README.md](./README.md) - Project overview
- [ARCHITECTURE_OVERVIEW.md](./ARCHITECTURE_OVERVIEW.md) - Complete technical documentation

---

Last updated: November 2025

