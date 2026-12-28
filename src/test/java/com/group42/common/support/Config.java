package com.group42.common.support;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Reads settings. Order: -D option, environment variable, config.local.properties, config.properties. */
public final class Config {

    private static final Properties SETTINGS = load();

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (value == null) {
            value = SETTINGS.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting: " + key + " (see README, Setup)");
        }
        return value;
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static double timeout() {
        return Double.parseDouble(get("timeout.ms"));
    }

    private static Properties load() {
        Properties settings = new Properties();
        try (InputStream shared = Config.class.getResourceAsStream("/config.properties")) {
            settings.load(shared);
            Path local = Path.of("config.local.properties");
            if (Files.exists(local)) {
                try (InputStream in = Files.newInputStream(local)) {
                    settings.load(in);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the config files", e);
        }
        return settings;
    }
}
