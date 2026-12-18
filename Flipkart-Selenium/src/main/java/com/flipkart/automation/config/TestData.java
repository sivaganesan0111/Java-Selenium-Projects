package com.flipkart.automation.config;

/**
 * Business test data from {@code testdata/testdata.properties}: products, sizes, brands and banners. Keeping it
 * apart from {@link ConfigReader} lets the data change without touching execution settings. Any key can be
 * overridden with {@code -Dkey=value}.
 */
public final class TestData {

    private static final PropertySource SOURCE = new PropertySource("testdata/testdata.properties");

    private TestData() {
    }

    /** Returns the value, failing fast when the key is missing or blank. */
    public static String get(String key) {
        return SOURCE.get(key);
    }

    public static int getInt(String key) {
        return SOURCE.getInt(key);
    }
}
