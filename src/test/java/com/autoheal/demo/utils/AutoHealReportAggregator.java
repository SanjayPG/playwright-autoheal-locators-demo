package com.autoheal.demo.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility to aggregate individual AutoHeal reports into a consolidated suite report
 */
public class AutoHealReportAggregator {
    private static final Logger logger = LoggerFactory.getLogger(AutoHealReportAggregator.class);

    public static class SelectorReport {
        public String originalSelector;
        public String actualSelector;
        public String strategy;
        public long executionTime;
        public boolean success;
        public String elementDescription;
        public int tokensUsed;
        public String reasoning;
        public String testContext;

        public SelectorReport(String originalSelector, String actualSelector, String strategy,
                            long executionTime, boolean success, String elementDescription,
                            int tokensUsed, String reasoning, String testContext) {
            this.originalSelector = originalSelector;
            this.actualSelector = actualSelector;
            this.strategy = strategy;
            this.executionTime = executionTime;
            this.success = success;
            this.elementDescription = elementDescription;
            this.tokensUsed = tokensUsed;
            this.reasoning = reasoning;
            this.testContext = testContext;
        }
    }

    /**
     * Auto-run aggregation for current test run
     */
    public static void generateConsolidatedReport() {
        String runDirectory = AutoHealSuiteConfig.getCurrentRunDirectory();

        // Debug: Also check project root for individual reports
        String projectRoot = System.getProperty("user.dir");
        System.out.println("🔧 Aggregator Debug - Looking for reports in run directory: " + runDirectory);
        System.out.println("🔧 Aggregator Debug - Also checking project root: " + projectRoot);

        // Try run directory first, then project root as fallback
        generateConsolidatedReport(runDirectory);

        // If no reports found in run directory (including subdirs), try project root
        File runDir = new File(runDirectory);
        List<File> jsonFiles = findJsonFilesRecursively(runDir);
        if (jsonFiles == null || jsonFiles.isEmpty()) {
            System.out.println("⚠️ No reports in run directory, trying project root...");
            generateConsolidatedReportFromProjectRoot(projectRoot, runDirectory);
        }
    }

    /**
     * Generate consolidated report from project root (fallback)
     * ONLY picks up reports from the current test run to avoid mixing old data
     */
    private static void generateConsolidatedReportFromProjectRoot(String projectRoot, String outputDir) {
        try {
            logger.info("Fallback: Looking for AutoHeal reports in project root: {}", projectRoot);

            // Get current run ID to filter only current run's reports
            String currentRunId = AutoHealSuiteConfig.getCurrentRunId();
            String currentDate = currentRunId.replace("run_", "").substring(0, 10); // Extract date: 2025-10-03

            File rootDir = new File(projectRoot);
            File[] jsonFiles = rootDir.listFiles((d, name) -> {
                // Only include JSON files from TODAY's run to avoid old data
                return name.contains("AutoHeal") &&
                       name.endsWith(".json") &&
                       !name.contains("TestSuite") &&
                       name.contains(currentDate); // Filter by current date
            });

            if (jsonFiles == null || jsonFiles.length == 0) {
                logger.warn("No individual AutoHeal JSON report files found in project root for current run ({})", currentDate);
                return;
            }

            logger.info("Found {} individual AutoHeal report files from current run ({}) in project root",
                       jsonFiles.length, currentDate);

            // Parse each JSON report file
            List<SelectorReport> allReports = new ArrayList<>();
            for (File jsonFile : jsonFiles) {
                try {
                    List<SelectorReport> reports = parseJsonReport(jsonFile);
                    allReports.addAll(reports);
                    logger.debug("Parsed {} selector reports from {}", reports.size(), jsonFile.getName());
                } catch (Exception e) {
                    logger.error("Failed to parse report file: {}", jsonFile.getName(), e);
                }
            }

            if (allReports.isEmpty()) {
                logger.warn("No selector reports found in any files");
                return;
            }

            // Generate consolidated HTML report in the output directory
            String consolidatedReportPath = outputDir + "/AutoHeal_Suite_Consolidated_Report_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".html";

            generateConsolidatedHtmlReport(allReports, consolidatedReportPath);

            logger.info("✅ Fallback: Consolidated AutoHeal suite report generated from project root: {}", consolidatedReportPath);

        } catch (Exception e) {
            logger.error("Failed to generate consolidated AutoHeal report from project root", e);
        }
    }

    /**
     * Manual aggregation for specified directory
     */
    public static void generateConsolidatedReport(String reportDirectory) {
        try {
            logger.info("Starting AutoHeal report aggregation from directory: {}", reportDirectory);

            File dir = new File(reportDirectory);
            if (!dir.exists() || !dir.isDirectory()) {
                logger.warn("Report directory does not exist: {}", reportDirectory);
                return;
            }

            // Find all AutoHeal JSON report files (including subdirectories for parallel execution)
            List<SelectorReport> allReports = new ArrayList<>();
            List<File> jsonFiles = findJsonFilesRecursively(dir);

            if (jsonFiles == null || jsonFiles.isEmpty()) {
                logger.warn("No AutoHeal JSON report files found in: {}", reportDirectory);
                return;
            }

            logger.info("Found {} AutoHeal report files to process", jsonFiles.size());

            // Parse each JSON report file
            for (File jsonFile : jsonFiles) {
                try {
                    List<SelectorReport> reports = parseJsonReport(jsonFile);
                    allReports.addAll(reports);
                    logger.debug("Parsed {} selector reports from {}", reports.size(), jsonFile.getName());
                } catch (Exception e) {
                    logger.error("Failed to parse report file: {}", jsonFile.getName(), e);
                }
            }

            if (allReports.isEmpty()) {
                logger.warn("No selector reports found in any files");
                return;
            }

            // Generate consolidated HTML report
            String consolidatedReportPath = reportDirectory + "/AutoHeal_Suite_Consolidated_Report_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".html";

            generateConsolidatedHtmlReport(allReports, consolidatedReportPath);

            logger.info("✅ Consolidated AutoHeal suite report generated: {}", consolidatedReportPath);

        } catch (Exception e) {
            logger.error("Failed to generate consolidated AutoHeal report", e);
        }
    }

    /**
     * Parse individual JSON report file
     */
    private static List<SelectorReport> parseJsonReport(File jsonFile) throws IOException {
        List<SelectorReport> reports = new ArrayList<>();

        try (FileReader reader = new FileReader(jsonFile)) {
            JsonObject jsonReport = JsonParser.parseReader(reader).getAsJsonObject();

            // Extract test context from filename or report metadata
            String testContext = jsonFile.getName().replace("_AutoHeal_Report.json", "");

            // Parse selector reports array
            if (jsonReport.has("selectorReports") && jsonReport.get("selectorReports").isJsonArray()) {
                JsonArray selectorReports = jsonReport.getAsJsonArray("selectorReports");

                for (int i = 0; i < selectorReports.size(); i++) {
                    JsonObject selectorReport = selectorReports.get(i).getAsJsonObject();

                    SelectorReport report = new SelectorReport(
                            getJsonString(selectorReport, "originalSelector"),
                            getJsonString(selectorReport, "actualSelector"),
                            getJsonString(selectorReport, "strategy"),
                            getJsonLong(selectorReport, "executionTimeMs"),
                            getJsonBoolean(selectorReport, "success"),
                            getJsonString(selectorReport, "elementDetails"),
                            getJsonInt(selectorReport, "tokensUsed"),
                            getJsonString(selectorReport, "reasoning"),
                            testContext
                    );

                    reports.add(report);
                }
            }
        }

        return reports;
    }

    /**
     * Generate consolidated HTML report with exact AutoHeal styling
     */
    private static void generateConsolidatedHtmlReport(List<SelectorReport> reports, String outputPath) throws IOException {
        StringBuilder html = new StringBuilder();

        // Calculate statistics
        int totalSelectors = reports.size();
        int successfulSelectors = (int) reports.stream().mapToInt(r -> r.success ? 1 : 0).sum();
        int domHealed = (int) reports.stream().filter(r -> r.strategy.contains("DOM")).count();
        int visualHealed = (int) reports.stream().filter(r -> r.strategy.contains("VISUAL")).count();
        int cached = (int) reports.stream().filter(r -> r.strategy.contains("CACHE")).count();
        int originalWorked = (int) reports.stream().filter(r -> r.strategy.contains("ORIGINAL")).count();
        double successRate = totalSelectors > 0 ? (double) successfulSelectors / totalSelectors * 100 : 0;

        String reportTimestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

        // Generate HTML with exact AutoHeal styling + Filters
        html.append("<!DOCTYPE html>\n<html>\n<head>\n")
                .append("<title>AutoHeal Suite Consolidated Report - Suite_").append(reportTimestamp).append("</title>\n")
                .append("<style>\n")
                .append("body { font-family: 'Segoe UI', Arial, sans-serif; margin: 20px; background: #f5f5f5; }\n")
                .append(".container { max-width: 1400px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }\n")
                .append("h1 { color: #2c3e50; border-bottom: 3px solid #3498db; padding-bottom: 10px; }\n")
                .append("h2 { color: #2c3e50; margin-top: 30px; }\n")
                .append(".stats { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin: 20px 0; }\n")
                .append(".stat-box { background: #ecf0f1; padding: 15px; border-radius: 5px; text-align: center; }\n")
                .append(".stat-value { font-size: 2em; font-weight: bold; color: #2980b9; }\n")
                .append("table { width: 100%; border-collapse: collapse; margin: 20px 0; }\n")
                .append("th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }\n")
                .append("th { background-color: #3498db; color: white; }\n")
                .append("tr:nth-child(even) { background-color: #f2f2f2; }\n")
                .append("tr:hover { background-color: #e8f4fd; }\n")
                .append(".original { background-color: #d5edda !important; }\n")
                .append(".dom-healed { background-color: #fff2cc !important; }\n")
                .append(".visual-healed { background-color: #ffe6e6 !important; }\n")
                .append(".cached { background-color: #e1f5fe !important; }\n")
                .append(".failed { background-color: #ffebee !important; }\n")
                .append(".info-section { background: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }\n")
                // Filter section styles
                .append(".filter-section { background: #f8f9fa; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #3498db; }\n")
                .append(".filter-section h3 { margin-top: 0; color: #2c3e50; }\n")
                .append(".filters { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin: 15px 0; }\n")
                .append(".filter-group { }\n")
                .append(".filter-group label { display: block; margin-bottom: 5px; font-weight: 600; color: #2c3e50; }\n")
                .append(".filter-select { width: 100%; padding: 8px 12px; border: 2px solid #bdc3c7; border-radius: 4px; background: white; }\n")
                .append(".filter-select:focus { border-color: #3498db; outline: none; }\n")
                .append(".filter-stats { text-align: center; margin: 15px 0; padding: 10px; background: #ecf0f1; border-radius: 4px; }\n")
                .append(".reset-btn { background: #e74c3c; color: white; border: none; padding: 10px 20px; border-radius: 4px; cursor: pointer; font-weight: 600; }\n")
                .append(".reset-btn:hover { background: #c0392b; }\n")
                .append(".search-box { width: 100%; padding: 8px 12px; border: 2px solid #bdc3c7; border-radius: 4px; }\n")
                .append(".search-box:focus { border-color: #3498db; outline: none; }\n")
                // Hide/show functionality
                .append(".hidden { display: none !important; }\n")
                .append("</style>\n</head>\n<body>\n");

        html.append("<div class='container'>\n")
                .append("<h1>[SUITE] AutoHeal Consolidated Test Report</h1>\n")
                .append("<p><strong>Test Run:</strong> Suite_").append(reportTimestamp).append("</p>\n")
                .append("<p><strong>Generated:</strong> ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("</p>\n");

        // Statistics section
        html.append("<div class='stats'>\n")
                .append("  <div class='stat-box'>\n")
                .append("    <div class='stat-value'>").append(totalSelectors).append("</div>\n")
                .append("    <div>Total Selectors</div>\n")
                .append("  </div>\n")
                .append("  <div class='stat-box'>\n")
                .append("    <div class='stat-value'>").append(originalWorked).append("</div>\n")
                .append("    <div>Original Worked</div>\n")
                .append("  </div>\n")
                .append("  <div class='stat-box'>\n")
                .append("    <div class='stat-value'>").append(domHealed).append("</div>\n")
                .append("    <div>DOM Healed</div>\n")
                .append("  </div>\n")
                .append("  <div class='stat-box'>\n")
                .append("    <div class='stat-value'>").append(visualHealed).append("</div>\n")
                .append("    <div>Visual Healed</div>\n")
                .append("  </div>\n")
                .append("  <div class='stat-box'>\n")
                .append("    <div class='stat-value'>").append(cached).append("</div>\n")
                .append("    <div>Cached Results</div>\n")
                .append("  </div>\n")
                .append("  <div class='stat-box'>\n")
                .append("    <div class='stat-value'>").append(String.format("%.1f%%", successRate)).append("</div>\n")
                .append("    <div>Success Rate</div>\n")
                .append("  </div>\n")
                .append("</div>\n");

        // AI Implementation Details section
        html.append("<h2>[AI] AI Implementation Details</h2>\n")
                .append("<div class='info-section'>\n")
                .append("<p><strong>Report Type:</strong> Consolidated Suite Report</p>\n")
                .append("<p><strong>Total Selector Operations:</strong> ").append(totalSelectors).append("</p>\n")
                .append("<p><strong>Success Rate:</strong> ").append(String.format("%.2f%%", successRate)).append("</p>\n")
                .append("<p><strong>Healing Breakdown:</strong> ").append(domHealed).append(" DOM + ").append(visualHealed).append(" Visual + ").append(cached).append(" Cached</p>\n")
                .append("</div>\n");

        // Filter Section
        html.append("<div class='filter-section'>\n")
                .append("<h3>Filter Results</h3>\n")
                .append("<div class='filters'>\n")
                .append("  <div class='filter-group'>\n")
                .append("    <label for='strategyFilter'>Strategy:</label>\n")
                .append("    <select id='strategyFilter' class='filter-select'>\n")
                .append("      <option value=''>All Strategies</option>\n")
                .append("    </select>\n")
                .append("  </div>\n")
                .append("  <div class='filter-group'>\n")
                .append("    <label for='statusFilter'>Status:</label>\n")
                .append("    <select id='statusFilter' class='filter-select'>\n")
                .append("      <option value=''>All Status</option>\n")
                .append("    </select>\n")
                .append("  </div>\n")
                .append("  <div class='filter-group'>\n")
                .append("    <label for='performanceFilter'>Performance:</label>\n")
                .append("    <select id='performanceFilter' class='filter-select'>\n")
                .append("      <option value=''>All Performance</option>\n")
                .append("    </select>\n")
                .append("  </div>\n")
                .append("  <div class='filter-group'>\n")
                .append("    <label for='searchBox'>Search:</label>\n")
                .append("    <input type='text' id='searchBox' class='search-box' placeholder='Search all columns...'>\n")
                .append("  </div>\n")
                .append("</div>\n")
                .append("<div class='filter-stats'>\n")
                .append("  <span id='resultCount'>Showing ").append(reports.size()).append(" of ").append(reports.size()).append(" results</span>\n")
                .append("  <button id='resetFilters' class='reset-btn'>Reset Filters</button>\n")
                .append("</div>\n")
                .append("</div>\n");

        // Detailed Selector Report Table
        html.append("<h2>[REPORT] Detailed Selector Report</h2>\n")
                .append("<table id='reportTable'>\n")
                .append("<tr><th>Original Selector</th><th>Strategy</th><th>Time (ms)</th><th>Status</th><th>Actual Selector</th><th>Element</th><th>Tokens</th><th>Reasoning</th><th>Test Context</th></tr>\n");

        for (SelectorReport report : reports) {
            String strategy = "";
            String cssClass = "";
            String status = report.success ? "[SUCCESS] SUCCESS" : "[FAILED] FAILED";

            // Determine strategy and CSS class
            if (report.strategy.contains("ORIGINAL")) {
                strategy = "[ORIG] Original Selector";
                cssClass = "original";
            } else if (report.strategy.contains("DOM")) {
                strategy = "[DOM] DOM Analysis (AI)";
                cssClass = "dom-healed";
            } else if (report.strategy.contains("VISUAL")) {
                strategy = "[VIS] Visual Analysis (AI)";
                cssClass = "visual-healed";
            } else if (report.strategy.contains("CACHE")) {
                strategy = "[CACHE] Cached Result";
                cssClass = "cached";
            } else {
                strategy = "[FAIL] Failed";
                cssClass = "failed";
            }

            html.append("<tr class='").append(cssClass).append("'>\n")
                    .append("  <td><code>").append(report.originalSelector).append("</code></td>\n")
                    .append("  <td>").append(strategy).append("</td>\n")
                    .append("  <td>").append(report.executionTime).append("</td>\n")
                    .append("  <td>").append(status).append("</td>\n")
                    .append("  <td>").append(report.actualSelector.equals("-") || !report.success ? "-" : "<code>" + report.actualSelector + "</code>").append("</td>\n")
                    .append("  <td>").append(report.elementDescription).append("</td>\n")
                    .append("  <td>").append(report.tokensUsed > 0 ? String.valueOf(report.tokensUsed) : "-").append("</td>\n")
                    .append("  <td>").append(report.reasoning).append("</td>\n")
                    .append("  <td>").append(report.testContext).append("</td>\n")
                    .append("</tr>\n");
        }

        html.append("</table>\n");

        // Add JavaScript for filtering functionality
        html.append("<script>\n")
                .append("// Filter functionality\n")
                .append("document.addEventListener('DOMContentLoaded', function() {\n")
                .append("    const table = document.getElementById('reportTable');\n")
                .append("    const rows = Array.from(table.querySelectorAll('tr')).slice(1); // Skip header\n")
                .append("    const strategyFilter = document.getElementById('strategyFilter');\n")
                .append("    const statusFilter = document.getElementById('statusFilter');\n")
                .append("    const performanceFilter = document.getElementById('performanceFilter');\n")
                .append("    const searchBox = document.getElementById('searchBox');\n")
                .append("    const resetBtn = document.getElementById('resetFilters');\n")
                .append("    const resultCount = document.getElementById('resultCount');\n")
                .append("\n")
                .append("    // Populate filter options dynamically\n")
                .append("    const strategies = new Set();\n")
                .append("    const statuses = new Set();\n")
                .append("    const performances = new Set();\n")
                .append("\n")
                .append("    rows.forEach(row => {\n")
                .append("        const cells = row.querySelectorAll('td');\n")
                .append("        if (cells.length >= 4) {\n")
                .append("            strategies.add(cells[1].textContent.trim());\n")
                .append("            statuses.add(cells[3].textContent.trim());\n")
                .append("            const time = parseInt(cells[2].textContent.trim());\n")
                .append("            if (time < 100) performances.add('Fast (<100ms)');\n")
                .append("            else if (time < 500) performances.add('Medium (100-500ms)');\n")
                .append("            else performances.add('Slow (>500ms)');\n")
                .append("        }\n")
                .append("    });\n")
                .append("\n")
                .append("    // Add options to dropdowns\n")
                .append("    strategies.forEach(s => {\n")
                .append("        const opt = document.createElement('option');\n")
                .append("        opt.value = s; opt.textContent = s;\n")
                .append("        strategyFilter.appendChild(opt);\n")
                .append("    });\n")
                .append("    statuses.forEach(s => {\n")
                .append("        const opt = document.createElement('option');\n")
                .append("        opt.value = s; opt.textContent = s;\n")
                .append("        statusFilter.appendChild(opt);\n")
                .append("    });\n")
                .append("    performances.forEach(p => {\n")
                .append("        const opt = document.createElement('option');\n")
                .append("        opt.value = p; opt.textContent = p;\n")
                .append("        performanceFilter.appendChild(opt);\n")
                .append("    });\n")
                .append("\n")
                .append("    // Filter function\n")
                .append("    function applyFilters() {\n")
                .append("        const strategyValue = strategyFilter.value;\n")
                .append("        const statusValue = statusFilter.value;\n")
                .append("        const performanceValue = performanceFilter.value;\n")
                .append("        const searchValue = searchBox.value.toLowerCase();\n")
                .append("        let visibleCount = 0;\n")
                .append("\n")
                .append("        rows.forEach(row => {\n")
                .append("            const cells = row.querySelectorAll('td');\n")
                .append("            let show = true;\n")
                .append("\n")
                .append("            if (cells.length >= 4) {\n")
                .append("                // Strategy filter\n")
                .append("                if (strategyValue && cells[1].textContent.trim() !== strategyValue) {\n")
                .append("                    show = false;\n")
                .append("                }\n")
                .append("                // Status filter\n")
                .append("                if (statusValue && cells[3].textContent.trim() !== statusValue) {\n")
                .append("                    show = false;\n")
                .append("                }\n")
                .append("                // Performance filter\n")
                .append("                if (performanceValue) {\n")
                .append("                    const time = parseInt(cells[2].textContent.trim());\n")
                .append("                    let perfCategory = '';\n")
                .append("                    if (time < 100) perfCategory = 'Fast (<100ms)';\n")
                .append("                    else if (time < 500) perfCategory = 'Medium (100-500ms)';\n")
                .append("                    else perfCategory = 'Slow (>500ms)';\n")
                .append("                    if (perfCategory !== performanceValue) show = false;\n")
                .append("                }\n")
                .append("                // Search filter\n")
                .append("                if (searchValue) {\n")
                .append("                    const rowText = Array.from(cells).map(c => c.textContent.toLowerCase()).join(' ');\n")
                .append("                    if (!rowText.includes(searchValue)) show = false;\n")
                .append("                }\n")
                .append("            }\n")
                .append("\n")
                .append("            row.style.display = show ? '' : 'none';\n")
                .append("            if (show) visibleCount++;\n")
                .append("        });\n")
                .append("\n")
                .append("        resultCount.textContent = `Showing ${visibleCount} of ${rows.length} results`;\n")
                .append("    }\n")
                .append("\n")
                .append("    // Reset function\n")
                .append("    function resetFilters() {\n")
                .append("        strategyFilter.value = '';\n")
                .append("        statusFilter.value = '';\n")
                .append("        performanceFilter.value = '';\n")
                .append("        searchBox.value = '';\n")
                .append("        applyFilters();\n")
                .append("    }\n")
                .append("\n")
                .append("    // Event listeners\n")
                .append("    strategyFilter.addEventListener('change', applyFilters);\n")
                .append("    statusFilter.addEventListener('change', applyFilters);\n")
                .append("    performanceFilter.addEventListener('change', applyFilters);\n")
                .append("    searchBox.addEventListener('input', applyFilters);\n")
                .append("    resetBtn.addEventListener('click', resetFilters);\n")
                .append("\n")
                .append("    // Initial count\n")
                .append("    resultCount.textContent = `Showing ${rows.length} of ${rows.length} results`;\n")
                .append("});\n")
                .append("</script>\n");

        html.append("</div>\n</body>\n</html>");

        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(html.toString());
        }
    }

    // Helper methods for JSON parsing
    private static String getJsonString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : "";
    }

    private static long getJsonLong(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsLong() : 0L;
    }

    private static int getJsonInt(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsInt() : 0;
    }

    private static boolean getJsonBoolean(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() && obj.get(key).getAsBoolean();
    }

    /**
     * Main method for manual execution
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java AutoHealReportAggregator <report-directory>");
            System.out.println("Example: java AutoHealReportAggregator test-reports/run_2025-09-23_15-30-45");
            return;
        }

        String reportDirectory = args[0];
        String projectRoot = System.getProperty("user.dir");
        System.out.println("🔧 Manual Aggregator Debug - Looking for reports in directory: " + reportDirectory);
        System.out.println("🔧 Manual Aggregator Debug - Also checking project root: " + projectRoot);

        // Try specified directory first, then project root as fallback
        generateConsolidatedReport(reportDirectory);

        // If no reports found in specified directory (including subdirs), try project root
        File reportDir = new File(reportDirectory);
        List<File> jsonFiles = findJsonFilesRecursively(reportDir);
        if (jsonFiles == null || jsonFiles.isEmpty()) {
            System.out.println("⚠️ No reports in specified directory, trying project root...");
            generateConsolidatedReportFromProjectRoot(projectRoot, reportDirectory);
        }
    }

    /**
     * Recursively find all JSON report files in directory and subdirectories
     * Needed for parallel execution where each test class writes to its own subdirectory
     */
    private static List<File> findJsonFilesRecursively(File directory) {
        List<File> jsonFiles = new ArrayList<>();

        if (!directory.exists() || !directory.isDirectory()) {
            return jsonFiles;
        }

        // Check files in current directory
        File[] files = directory.listFiles((d, name) -> name.endsWith("_AutoHeal_Report.json"));
        if (files != null) {
            for (File file : files) {
                jsonFiles.add(file);
            }
        }

        // Recursively check subdirectories
        File[] subdirs = directory.listFiles(File::isDirectory);
        if (subdirs != null) {
            for (File subdir : subdirs) {
                jsonFiles.addAll(findJsonFilesRecursively(subdir));
            }
        }

        return jsonFiles;
    }
}