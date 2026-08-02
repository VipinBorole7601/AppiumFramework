package com.company.mobile.listeners;

import com.company.mobile.driver.DriverManager;
import com.company.mobile.reporting.ExtentReportManager;
import com.company.mobile.utils.ScreenshotUtils;
import io.appium.java_client.AppiumDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {
    @Override
    public void onStart(ITestContext context) {
        ExtentReportManager.initializeReport();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentReportManager.createTest(result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReportManager.getTest().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentReportManager.getTest().fail(result.getThrowable());
        AppiumDriver driver = DriverManager.getNullableDriver();
        if (driver != null) {
            String screenshotPath = ScreenshotUtils.capture(driver, result.getMethod().getMethodName());
            ExtentReportManager.getTest().addScreenCaptureFromPath(screenshotPath);
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentReportManager.flushReport();
        ExtentReportManager.unloadTest();
    }
}
