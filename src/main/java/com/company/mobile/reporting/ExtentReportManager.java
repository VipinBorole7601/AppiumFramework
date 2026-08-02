package com.company.mobile.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ExtentReportManager {
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> EXTENT_TEST = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static synchronized void initializeReport() {
        if (extentReports != null) {
            return;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = "reports/extent-report-" + timestamp + ".html";
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Framework", "Appium Java");
    }

    public static void createTest(String testName) {
        initializeReport();
        EXTENT_TEST.set(extentReports.createTest(testName));
    }

    public static ExtentTest getTest() {
        ExtentTest test = EXTENT_TEST.get();
        if (test == null) {
            throw new IllegalStateException("Extent test context not available for current thread.");
        }
        return test;
    }

    public static synchronized void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }

    public static void unloadTest() {
        EXTENT_TEST.remove();
    }
}
