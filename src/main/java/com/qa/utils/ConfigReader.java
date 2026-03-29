package com.qa.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader — Loads properties from config/config.properties on the classpath.
 * Provides static accessors with default fallback values.
 */
public class ConfigReader {

    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();
    private static final String CONFIG_PATH = "config/config.properties";

    static {
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_PATH)) {
            if (is == null) {
                logger.error("config.properties not found at classpath:{}", CONFIG_PATH);
                throw new RuntimeException("Missing config file: " + CONFIG_PATH);
            }
            properties.load(is);
            logger.info("Configuration loaded from {}", CONFIG_PATH);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    private ConfigReader() {}

    /**
     * Returns property value or throws if missing (no default).
     */
    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Missing required config key: " + key);
        }
        return value.trim();
    }

    /**
     * Returns property value or the provided default if key is absent.
     */
    public static String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }

    /**
     * Returns the base URL from config.
     */
    public static String getBaseUrl() {
        return get("base.url");
    }
}
