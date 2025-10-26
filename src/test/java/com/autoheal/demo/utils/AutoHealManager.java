package com.autoheal.demo.utils;

import com.autoheal.AutoHealLocator;
import com.autoheal.config.AIConfig;
import com.autoheal.config.AutoHealConfiguration;
import com.autoheal.config.CacheConfig;
import com.autoheal.config.PerformanceConfig;
import com.autoheal.config.ReportingConfig;
import com.autoheal.impl.adapter.PlaywrightWebAutomationAdapter;
import com.autoheal.model.AIProvider;
import com.autoheal.model.ExecutionStrategy;
import com.microsoft.playwright.Page;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.Properties;

import static com.autoheal.config.ReportingConfig.enabledWithDefaults;

/**
 * Factory class to create and configure AutoHealLocator instances for Playwright
 * Pattern matches Selenium AutoHealManager implementation exactly
 */
public class AutoHealManager {

    /**
     * Create AutoHeal with minimal configuration (uses defaults)
     * <p>
     * Prerequisites - Set your API key as environment variable:
     * - Windows CMD: set GEMINI_API_KEY=your-api-key
     * - Windows PowerShell: $env:GEMINI_API_KEY="your-api-key"
     * - Mac/Linux: export GEMINI_API_KEY=your-api-key
     * <p>
     * Default parameters used:
     * - AI Provider: GOOGLE_GEMINI
     * - AI Timeout: 30 seconds
     * - AI Max Retries: 3
     * - Visual Analysis: enabled
     * - Cache: PERSISTENT_FILE (10,000 entries, 24h expiry)
     * - Reporting: enabled (reports in current directory)
     *
     * @param page Playwright Page object
     * @return Configured AutoHealLocator instance
     */
    public static AutoHealLocator createMinimalAutoHeal(Page page) {
        AutoHealConfiguration config = AutoHealConfiguration.builder()
                .ai(AIConfig.builder()
                        .provider(AIProvider.GOOGLE_GEMINI)
                        .apiKey(System.getenv("GEMINI_API_KEY"))
                        .timeout(Duration.ofSeconds(30))
                        .maxRetries(3)
                        .visualAnalysisEnabled(true)
                        .build())
                .cache(CacheConfig.builder()
                        .cacheType(CacheConfig.CacheType.PERSISTENT_FILE)
                        .maximumSize(10000)
                        .expireAfterWrite(Duration.ofHours(24))
                        .expireAfterAccess(Duration.ofHours(2))
                        .recordStats(true)
                        .build())
                .reporting(enabledWithDefaults())
                .build();

        return AutoHealLocator.builder()
                .withWebAdapter(new PlaywrightWebAutomationAdapter(page))
                .withConfiguration(config)
                .build();
    }

    /**
     * Create AutoHeal with full configuration from properties file
     * Reads configuration from autoheal.properties in classpath
     *
     * @param page Playwright Page object
     * @return Configured AutoHealLocator instance
     */
    public static AutoHealLocator createFullAutoHeal(Page page) {
        return createFullAutoHeal(page, "AutoHeal");
    }

    /**
     * Create AutoHeal with full configuration and custom report prefix
     * Integrates with TestNG suite reporting
     *
     * @param page         Playwright Page object
     * @param reportPrefix Prefix for report files (usually test class name)
     * @return Configured AutoHealLocator instance
     */
    public static AutoHealLocator createFullAutoHeal(Page page, String reportPrefix) {
        // Create cache directory if it doesn't exist
        createCacheDirectoryIfNeeded();

        // Load properties
        Properties props = new Properties();
        try (InputStream input = AutoHealManager.class.getClassLoader()
                .getResourceAsStream("autoheal.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load autoheal.properties", e);
        }

        // Debug logging
        String outputDir = new File(AutoHealSuiteConfig.getCurrentRunDirectory()).getAbsolutePath();
        System.out.println("🔧 AutoHeal Debug - Output Directory: " + outputDir);
        System.out.println("🔧 AutoHeal Debug - Generate Individual Reports: " + AutoHealSuiteConfig.isGenerateIndividualReports());
        System.out.println("🔧 AutoHeal Debug - Reporting Enabled: " + props.getProperty("autoheal.reporting.enabled", "true"));

        // Resolve API key (supports ${ENV_VAR} syntax or direct value)
        String apiKeyValue = props.getProperty("autoheal.ai.api-key");
        if (apiKeyValue != null && apiKeyValue.startsWith("${") && apiKeyValue.endsWith("}")) {
            String envVarName = apiKeyValue.substring(2, apiKeyValue.length() - 1);
            apiKeyValue = System.getenv(envVarName);
            System.out.println("🔑 Resolved API key from environment variable: " + envVarName);
        }

        AutoHealConfiguration config = AutoHealConfiguration.builder()
                .ai(AIConfig.builder()
                        .provider(AIProvider.valueOf(props.getProperty("autoheal.ai.provider", "GOOGLE_GEMINI")))
                        .apiKey(apiKeyValue)
                        .model(props.getProperty("autoheal.ai.model", "gemini-2.0-flash"))
                        .timeout(Duration.ofSeconds(30))
                        .maxRetries(Integer.parseInt(props.getProperty("autoheal.ai.max-retries", "3")))
                        .visualAnalysisEnabled(Boolean.parseBoolean(props.getProperty("autoheal.ai.visual-analysis-enabled", "true")))
                        .build())
                .cache(CacheConfig.builder()
                        .cacheType(CacheConfig.CacheType.valueOf(props.getProperty("autoheal.cache.type", "PERSISTENT_FILE")))
                        .maximumSize(Integer.parseInt(props.getProperty("autoheal.cache.maximum-size", "10000")))
                        .expireAfterWrite(Duration.ofHours(24))
                        .expireAfterAccess(Duration.ofHours(2))
                        .recordStats(Boolean.parseBoolean(props.getProperty("autoheal.cache.record-stats", "true")))
                        .build())
                .performance(PerformanceConfig.builder()
                        .threadPoolSize(Integer.parseInt(props.getProperty("autoheal.performance.thread-pool-size", "4")))
                        .elementTimeout(Duration.ofSeconds(45))
                        .enableMetrics(Boolean.parseBoolean(props.getProperty("autoheal.performance.enable-metrics", "true")))
                        .executionStrategy(ExecutionStrategy.valueOf(props.getProperty("autoheal.performance.execution-strategy", "SMART_SEQUENTIAL")))
                        .build())
                .reporting(ReportingConfig.builder()
                        .enabled(Boolean.parseBoolean(props.getProperty("autoheal.reporting.enabled", "true")) && AutoHealSuiteConfig.isGenerateIndividualReports())
                        .generateHTML(Boolean.parseBoolean(props.getProperty("autoheal.reporting.generate-html", "true")))
                        .generateJSON(Boolean.parseBoolean(props.getProperty("autoheal.reporting.generate-json", "true")))
                        .generateText(Boolean.parseBoolean(props.getProperty("autoheal.reporting.generate-text", "true")))
                        .consoleLogging(Boolean.parseBoolean(props.getProperty("autoheal.reporting.console-logging", "true")))
                        // Use test-class-specific subdirectory to avoid filename collisions in parallel execution
                        .outputDirectory(new File(AutoHealSuiteConfig.getCurrentRunDirectory() + "/" + reportPrefix).getAbsolutePath())
                        .reportNamePrefix(reportPrefix)  // Still set prefix for safety
                        .build())
                .build();

        return AutoHealLocator.builder()
                .withWebAdapter(new PlaywrightWebAutomationAdapter(page))
                .withConfiguration(config)
                .build();
    }

    /**
     * Create cache directory if it doesn't exist
     * This ensures the persistent file cache can work properly
     */
    private static void createCacheDirectoryIfNeeded() {
        // Default cache directory for PERSISTENT_FILE cache type
        File cacheDir = new File("target/autoheal-cache");

        if (!cacheDir.exists()) {
            boolean created = cacheDir.mkdirs();
            if (created) {
                System.out.println("✅ Created AutoHeal cache directory: " + cacheDir.getAbsolutePath());
            } else {
                System.out.println("❌ Failed to create AutoHeal cache directory: " + cacheDir.getAbsolutePath());
            }
        } else {
            System.out.println("📁 AutoHeal cache directory already exists: " + cacheDir.getAbsolutePath());

            // List existing cache files for debugging
            File[] cacheFiles = cacheDir.listFiles();
            if (cacheFiles != null && cacheFiles.length > 0) {
                System.out.println("🗂️  Found " + cacheFiles.length + " cache files:");
                for (File file : cacheFiles) {
                    System.out.println("   - " + file.getName() + " (" + file.length() + " bytes)");
                }
            } else {
                System.out.println("📝 Cache directory is empty - first run or cache expired");
            }
        }
    }

    public static void clearCacheDirectory() throws IOException {
        File cacheDir = new File(System.getProperty("user.home") + "/.autoheal/cache");
        if (cacheDir.exists()) {
            Files.walk(Paths.get(cacheDir.getPath()))
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(file -> {
                        if (!file.delete()) {
                            System.err.println("Failed to delete: " + file);
                        }
                    });
        }
    }
}
