package com.vinasoy.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads platform + environment specific properties.
 * Resolution order: -Dkey=value (system property) > properties file > default.
 */
public final class ConfigManager {

    private static volatile Properties properties;

    private ConfigManager() {
    }

    public static synchronized void load() {
        if (properties != null) {
            return;
        }
        String platform = System.getProperty("platform", "android").toLowerCase();
        String env = System.getProperty("env", "staging").toLowerCase();
        String fileName = String.format("config/%s-%s.properties", platform, env);

        Properties loaded = new Properties();
        try (InputStream stream = ConfigManager.class.getClassLoader().getResourceAsStream(fileName)) {
            if (stream == null) {
                throw new IllegalStateException("Config file not found on classpath: " + fileName);
            }
            loaded.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config file: " + fileName, e);
        }
        properties = loaded;
    }

    public static String get(String key) {
        Properties properties = ConfigManager.properties;
        if (properties == null) {
            throw new IllegalStateException("ConfigManager.load() must be called before get()");
        }
        String systemOverride = System.getProperty(key);
        if (systemOverride != null) {
            return systemOverride;
        }
        return properties.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Integer.parseInt(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : Boolean.parseBoolean(value);
    }

    public static synchronized void unload() {
        properties = null;
    }
}
