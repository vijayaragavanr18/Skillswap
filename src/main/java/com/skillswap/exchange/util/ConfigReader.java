package com.skillswap.exchange.util;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Reads configuration from config.properties file.
 */
public class ConfigReader {
    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties;

    static {
        properties = new Properties();
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                properties.load(is);
                LoggerUtil.info("Configuration loaded successfully from classpath: " + CONFIG_FILE);
            } else {
                throw new IOException("File not found in classpath: " + CONFIG_FILE);
            }
        } catch (Exception e) {
            LoggerUtil.error("Failed to load configuration file: " + CONFIG_FILE, e);
            // Set defaults
            properties.setProperty("db.url", "jdbc:postgresql://localhost:5432/skillswap_db");
            properties.setProperty("db.username", "postgres");
            properties.setProperty("db.password", "your_password");
            properties.setProperty("initial.credits", "10");
            properties.setProperty("max.credit.limit", "1000");
            properties.setProperty("overdraft.limit", "10");
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double getDouble(String key, double defaultValue) {
        try {
            return Double.parseDouble(properties.getProperty(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
