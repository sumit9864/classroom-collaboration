package com.classroom.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Singleton configuration loader.
 * Reads {@code config.properties} from the classpath and provides typed accessors.
 * Falls back to default values if a property is missing.
 */
public class AppConfig {

    private static final Logger LOGGER = Logger.getLogger(AppConfig.class.getName());
    private static AppConfig instance;

    private final Properties properties = new Properties();

    private AppConfig() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                LOGGER.warning("config.properties not found on classpath. Using defaults.");
                return;
            }
            properties.load(input);
            LOGGER.info("config.properties loaded successfully.");
        } catch (IOException e) {
            LOGGER.severe("Failed to load config.properties: " + e.getMessage());
        }
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public int getServerPort() {
        return Integer.parseInt(properties.getProperty("server.port", "9090"));
    }

    public int getMaxClients() {
        return Integer.parseInt(properties.getProperty("server.max.clients", "30"));
    }

    public int getSessionTimeoutSeconds() {
        return Integer.parseInt(properties.getProperty("server.session.timeout.seconds", "300"));
    }

    public String getLoggingLevel() {
        return properties.getProperty("logging.level", "INFO");
    }
}
