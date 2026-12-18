package com.flipkart.automation.config;

import java.time.Duration;
import java.util.Optional;

/**
 * Execution settings from {@code config.properties}: browser, timeouts, Grid URL and retries. Business test data
 * lives separately in {@link TestData}. Any key can be overridden with {@code -Dkey=value}.
 */
public final class ConfigReader {

    private static final PropertySource SOURCE = new PropertySource("config.properties");

    private ConfigReader() {
    }

    /** Returns the configured value, failing fast when the key is missing or blank. */
    public static String get(String key) {
        return SOURCE.get(key);
    }

    /** Returns the value of an optional setting, such as {@code gridUrl}, or empty when it is not set. */
    public static Optional<String> find(String key) {
        return SOURCE.find(key);
    }

    public static int getInt(String key) {
        return SOURCE.getInt(key);
    }

    public static boolean getBoolean(String key) {
        return SOURCE.getBoolean(key);
    }

    /** Reads a timeout expressed in whole seconds. */
    public static Duration getSeconds(String key) {
        return SOURCE.getSeconds(key);
    }
}
