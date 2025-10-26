package com.autoheal.demo.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Configuration class for AutoHeal Suite Report Aggregator
 * Manages suite-level settings and unique run identification
 */
public class AutoHealSuiteConfig {
    private static boolean generateIndividualReports = true;
    private static String outputDirectory = "test-reports";
    private static boolean autoRunAfterSuite = true;
    private static String currentRunId = null;

    // Generate unique run ID for current test execution
    static {
        currentRunId = "run_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
    }

    public static boolean isGenerateIndividualReports() {
        return generateIndividualReports;
    }

    public static void setGenerateIndividualReports(boolean generateIndividualReports) {
        AutoHealSuiteConfig.generateIndividualReports = generateIndividualReports;
    }

    public static String getOutputDirectory() {
        return outputDirectory;
    }

    public static void setOutputDirectory(String outputDirectory) {
        AutoHealSuiteConfig.outputDirectory = outputDirectory;
    }

    public static boolean isAutoRunAfterSuite() {
        return autoRunAfterSuite;
    }

    public static void setAutoRunAfterSuite(boolean autoRunAfterSuite) {
        AutoHealSuiteConfig.autoRunAfterSuite = autoRunAfterSuite;
    }

    public static String getCurrentRunId() {
        return currentRunId;
    }

    public static String getCurrentRunDirectory() {
        return outputDirectory + "/" + currentRunId;
    }

    public static void resetRunId() {
        currentRunId = "run_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
    }
}
