package com.flipkart.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Optional;
import java.util.Properties;

/**
 * A properties file on the classpath. A JVM system property with the same key (for example
 * {@code -Dbrowser=firefox}) always takes precedence over the file, so every value can be overridden from Maven.
 */
final class PropertySource {

    private final String resource;
    private final Properties properties;

    PropertySource(String resource) {
        this.resource = resource;
        this.properties = load(resource);
    }

    /** Returns the value, or empty when the key is missing or blank. */
    Optional<String> find(String key) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = properties.getProperty(key);
        }
        return value == null || value.isBlank() ? Optional.empty() : Optional.of(value.trim());
    }

    /** Returns the value, failing fast when the key is missing or blank. */
    String get(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException("Missing value '" + key + "' in " + resource));
    }

    int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("'" + key + "' in " + resource + " must be a whole number but was: " + value, e);
        }
    }

    boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    Duration getSeconds(String key) {
        return Duration.ofSeconds(getInt(key));
    }

    private static Properties load(String resource) {
        try (InputStream input = PropertySource.class.getClassLoader().getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException(resource + " was not found on the classpath");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read " + resource, e);
        }
    }
}
