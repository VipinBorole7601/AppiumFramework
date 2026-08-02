package com.company.mobile.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class FrameworkConfig {
    private static final FrameworkConfig INSTANCE = new FrameworkConfig();
    private final Properties properties = new Properties();

    private FrameworkConfig() {
        load();
    }

    public static FrameworkConfig getInstance() {
        return INSTANCE;
    }

    private void load() {
        String platform = System.getProperty("platform", "android").toLowerCase(Locale.ROOT);
        String environment = System.getProperty("environment", "qa").toLowerCase(Locale.ROOT);
        String resourceFile = "config/" + environment + "-" + platform + ".properties";

        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourceFile)) {
            if (inputStream == null) {
                throw new IllegalStateException("Config file not found on classpath: " + resourceFile);
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load config from: " + resourceFile, e);
        }
    }

    public String getPlatform() {
        return System.getProperty("platform", "android").toLowerCase(Locale.ROOT);
    }

    public String getRequired(String key) {
        String value = getOptional(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required config key: " + key);
        }
        return value;
    }

    public String getOptional(String key) {
        String overrideValue = System.getProperty(key);
        return overrideValue != null ? overrideValue : properties.getProperty(key);
    }

    public boolean getBoolean(String key) {
        return Boolean.parseBoolean(getRequired(key));
    }

    public int getInt(String key) {
        return Integer.parseInt(getRequired(key));
    }
}
