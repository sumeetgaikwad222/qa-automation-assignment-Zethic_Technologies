package com.qa.utilities;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (InputStream file = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (file == null) {
                throw new IllegalStateException("Could not find config.properties");
            }
            properties.load(file);
        } catch (IOException error) {
            throw new IllegalStateException("Could not load config.properties", error);
        }
    }

    private ConfigReader() {}

    public static String getProperty(String key) {
        String environmentKey = key.replace('.', '_')
                .replaceAll("([a-z])([A-Z])", "$1_$2")
                .toUpperCase(Locale.ROOT);
        String value = System.getProperty(key, System.getenv(environmentKey));
        if (value == null) {
            value = properties.getProperty(key);
        }
        if (value == null) {
            throw new IllegalArgumentException("Missing config property: " + key);
        }
        return value;
    }

    public static int getIntProperty(String key) {
        return Integer.parseInt(getProperty(key));
    }

    public static boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(getProperty(key));
    }
}
