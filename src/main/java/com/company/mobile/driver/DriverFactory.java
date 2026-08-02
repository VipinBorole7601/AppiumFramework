package com.company.mobile.driver;

import com.company.mobile.config.CapabilityFactory;
import com.company.mobile.config.FrameworkConfig;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static void initializeDriver() {
        FrameworkConfig config = FrameworkConfig.getInstance();
        String platform = config.getPlatform();

        AppiumDriver driver = switch (platform) {
            case "android" -> new AndroidDriver(resolveServerUrl(config), CapabilityFactory.createAndroidOptions());
            case "ios" -> new IOSDriver(resolveServerUrl(config), CapabilityFactory.createIosOptions());
            default -> throw new IllegalArgumentException("Unsupported platform for driver init: " + platform);
        };

        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        DriverManager.setDriver(driver);
    }

    public static void quitDriver() {
        AppiumDriver driver = DriverManager.getNullableDriver();
        if (driver != null) {
            driver.quit();
            DriverManager.unload();
        }
    }

    private static URL resolveServerUrl(FrameworkConfig config) {
        String serverUrl = config.getRequired("appiumServerUrl");
        try {
            return URI.create(serverUrl).toURL();
        } catch (IllegalArgumentException | MalformedURLException e) {
            throw new IllegalStateException("Invalid appiumServerUrl: " + serverUrl, e);
        }
    }
}
