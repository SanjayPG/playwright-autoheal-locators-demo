package com.autoheal.demo.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.io.IOException;

/**
 * TestNG Suite Listener for AutoHeal Report Aggregation
 * Automatically generates consolidated report after suite completion
 */
public class AutoHealSuiteListener implements ISuiteListener {
    private static final Logger logger = LoggerFactory.getLogger(AutoHealSuiteListener.class);

    @Override
    public void onStart(ISuite suite) {
        logger.info("🚀 Starting AutoHeal Test Suite: {} (Run ID: {})",
                   suite.getName(), AutoHealSuiteConfig.getCurrentRunId());

        // Create run directory
        String runDirectory = AutoHealSuiteConfig.getCurrentRunDirectory();
        java.io.File dir = new java.io.File(runDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
            logger.info("Created report directory: {}", runDirectory);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        logger.info("🏁 Finishing AutoHeal Test Suite: {}", suite.getName());

        // Wait for all test classes to finish writing their reports (important for parallel execution)
        try {
            logger.info("⏳ Waiting 3 seconds for all test reports to be written...");
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Move individual reports from project root to run directory
        moveReportsToRunDirectory();

        // Wait a bit more to ensure all files are moved
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Generate consolidated report if auto-run is enabled
        if (AutoHealSuiteConfig.isAutoRunAfterSuite()) {
            try {
                AutoHealReportAggregator.generateConsolidatedReport();
                logger.info("✅ AutoHeal consolidated report generated automatically");
            } catch (Exception e) {
                logger.error("Failed to generate consolidated AutoHeal report", e);
            }
        } else {
            logger.info("ℹ️ Auto-run disabled. Run manually: java AutoHealReportAggregator {}",
                       AutoHealSuiteConfig.getCurrentRunDirectory());
        }
    }

    /**
     * Move individual AutoHeal reports from project root to current run directory
     * Groups reports by timestamp to handle parallel execution properly
     */
    private void moveReportsToRunDirectory() {
        try {
            String projectRoot = System.getProperty("user.dir");
            String runDirectory = AutoHealSuiteConfig.getCurrentRunDirectory();
            String currentDate = AutoHealSuiteConfig.getCurrentRunId().replace("run_", "").substring(0, 10);

            logger.info("📁 Looking for reports in: {}", projectRoot);
            logger.info("📅 Searching for date: {}", currentDate);

            java.io.File rootDir = new java.io.File(projectRoot);
            java.io.File[] reportFiles = rootDir.listFiles((d, name) ->
                name.contains("AutoHeal") &&
                name.contains(currentDate) &&
                !name.contains("Suite") &&  // Exclude consolidated reports
                (name.endsWith(".json") || name.endsWith(".html") || name.endsWith(".txt"))
            );

            if (reportFiles != null && reportFiles.length > 0) {
                logger.info("📊 Found {} individual report files to move", reportFiles.length);

                // Group files by timestamp (format: AutoHeal_YYYY-MM-DD_HH-mm-ss_*)
                java.util.Map<String, java.util.List<java.io.File>> filesByTimestamp = new java.util.HashMap<>();

                for (java.io.File file : reportFiles) {
                    String filename = file.getName();
                    // Extract timestamp: AutoHeal_2025-10-04_00-49-43_AutoHeal_Report.json -> 2025-10-04_00-49-43
                    if (filename.startsWith("AutoHeal_")) {
                        String[] parts = filename.split("_");
                        if (parts.length >= 3) {
                            String timestamp = parts[1] + "_" + parts[2];
                            filesByTimestamp.computeIfAbsent(timestamp, k -> new java.util.ArrayList<>()).add(file);
                        }
                    }
                }

                logger.info("  - Found {} unique test runs (by timestamp)", filesByTimestamp.size());

                int movedCount = 0;
                int subdirCount = 0;

                // Move each timestamp group to its own subdirectory or directly to run directory
                for (java.util.Map.Entry<String, java.util.List<java.io.File>> entry : filesByTimestamp.entrySet()) {
                    String timestamp = entry.getKey();
                    java.util.List<java.io.File> files = entry.getValue();

                    // If multiple timestamp groups (parallel execution), create subdirectories
                    String targetDir;
                    if (filesByTimestamp.size() > 1) {
                        targetDir = runDirectory + "/run_" + timestamp;
                        java.io.File subdir = new java.io.File(targetDir);
                        if (!subdir.exists()) {
                            subdir.mkdirs();
                            subdirCount++;
                        }
                        logger.info("📁 Created subdirectory for timestamp {}: {}", timestamp, targetDir);
                    } else {
                        // Single test run (sequential), move directly to run directory
                        targetDir = runDirectory;
                    }

                    for (java.io.File file : files) {
                        java.io.File destination = new java.io.File(targetDir + "/" + file.getName());
                        if (file.renameTo(destination)) {
                            logger.info("✅ Moved: {} -> {}", file.getName(), targetDir);
                            movedCount++;
                        } else {
                            logger.warn("❌ Failed to move: {}", file.getName());
                        }
                    }
                }

                logger.info("📊 Successfully moved {}/{} reports into {} location(s)",
                           movedCount, reportFiles.length, filesByTimestamp.size());
            } else {
                logger.warn("⚠️ No AutoHeal reports found in project root for date: {}", currentDate);
                logger.warn("   This might indicate reports weren't generated or have different timestamps");
            }
        } catch (Exception e) {
            logger.error("❌ Error moving reports to run directory", e);
        }

//        try {
//            clearCacheDirectory();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
    }
}