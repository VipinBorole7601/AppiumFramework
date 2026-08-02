package com.company.mobile.utils;

import io.appium.java_client.AppiumDriver;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtils {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static String capture(AppiumDriver driver, String testName) {
        File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        String folderPath = "screenshots";
        String fileName = testName + "_" + LocalDateTime.now().format(FORMATTER) + ".png";
        File destination = new File(folderPath, fileName);

        try {
            FileUtils.forceMkdirParent(destination);
            FileUtils.copyFile(srcFile, destination);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save screenshot: " + destination.getAbsolutePath(), e);
        }

        return destination.getPath();
    }
}
