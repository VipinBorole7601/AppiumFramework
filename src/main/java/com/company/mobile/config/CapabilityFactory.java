package com.company.mobile.config;

import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.time.Duration;
import java.util.function.Consumer;

public final class CapabilityFactory {
    private CapabilityFactory() {
    }

    public static UiAutomator2Options createAndroidOptions() {
        return createAndroidOptions(FrameworkConfig.getInstance());
    }

    public static XCUITestOptions createIosOptions() {
        return createIosOptions(FrameworkConfig.getInstance());
    }

    private static UiAutomator2Options createAndroidOptions(FrameworkConfig config) {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setDeviceName(config.getRequired("deviceName"))
                .setNoReset(config.getBoolean("noReset"))
                .setFullReset(config.getBoolean("fullReset"))
                .setAutoGrantPermissions(config.getBoolean("autoGrantPermissions"))
                .setNewCommandTimeout(Duration.ofSeconds(config.getInt("newCommandTimeout")));

        setIfPresent(config.getOptional("platformVersion"), options::setPlatformVersion);
        setIfPresent(config.getOptional("udid"), options::setUdid);
        setIfPresent(config.getOptional("app"), options::setApp);
        setIfPresent(config.getOptional("appPackage"), options::setAppPackage);
        setIfPresent(config.getOptional("appActivity"), options::setAppActivity);
        return options;
    }

    private static XCUITestOptions createIosOptions(FrameworkConfig config) {
        XCUITestOptions options = new XCUITestOptions()
                .setPlatformName("iOS")
                .setAutomationName("XCUITest")
                .setDeviceName(config.getRequired("deviceName"))
                .setNoReset(config.getBoolean("noReset"))
                .setFullReset(config.getBoolean("fullReset"))
                .setNewCommandTimeout(Duration.ofSeconds(config.getInt("newCommandTimeout")));

        setIfPresent(config.getOptional("platformVersion"), options::setPlatformVersion);
        setIfPresent(config.getOptional("udid"), options::setUdid);
        setIfPresent(config.getOptional("app"), options::setApp);
        setIfPresent(config.getOptional("bundleId"), options::setBundleId);
        setIfPresent(config.getOptional("xcodeOrgId"), value -> options.amend("xcodeOrgId", value));
        setIfPresent(config.getOptional("xcodeSigningId"), value -> options.amend("xcodeSigningId", value));
        setIfPresent(config.getOptional("updatedWDABundleId"), value -> options.amend("updatedWDABundleId", value));
        return options;
    }

    private static void setIfPresent(String value, Consumer<String> setter) {
        if (value != null && !value.isBlank()) {
            setter.accept(value);
        }
    }
}
