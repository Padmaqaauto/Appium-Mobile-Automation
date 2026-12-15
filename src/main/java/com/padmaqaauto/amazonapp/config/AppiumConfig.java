package com.padmaqaauto.amazonapp.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppiumConfig {
    private static final String CONFIG_RESOURCE = "/appium.properties";

    private final Properties properties = new Properties();

    public AppiumConfig() {
        try (InputStream input = AppiumConfig.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Missing configuration resource: " + CONFIG_RESOURCE);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load Appium configuration", e);
        }
    }

    public URL serverUrl() {
        String value = setting("appium.server.url", "APPIUM_SERVER_URL");
        try {
            return URI.create(value).toURL();
        } catch (IllegalArgumentException | MalformedURLException e) {
            throw new IllegalStateException("Invalid Appium server URL: " + value, e);
        }
    }

    public String platformName() {
        return setting("appium.platform.name", "ANDROID_PLATFORM_NAME");
    }

    public String platformVersion() {
        return setting("appium.platform.version", "ANDROID_PLATFORM_VERSION");
    }

    public String deviceName() {
        return setting("appium.device.name", "ANDROID_DEVICE_NAME");
    }

    public String udid() {
        return setting("appium.device.udid", "ANDROID_UDID");
    }

    public String automationName() {
        return setting("appium.automation.name", "APPIUM_AUTOMATION_NAME");
    }

    public String appPath() {
        String configuredPath = setting("appium.app.path", "APPIUM_APP_PATH");
        if (configuredPath.isBlank()) {
            throw new IllegalStateException(
                    "Set appium.app.path in appium.properties or provide APPIUM_APP_PATH");
        }

        Path app = Path.of(configuredPath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(app)) {
            throw new IllegalStateException("Configured app file does not exist: " + app);
        }
        return app.toString();
    }

    public String appPackage() {
        return setting("appium.app.package", "ANDROID_APP_PACKAGE");
    }

    public String appActivity() {
        return setting("appium.app.activity", "ANDROID_APP_ACTIVITY");
    }

    public int adbExecTimeoutMillis() {
        return positiveIntegerSetting("appium.adb.exec.timeout", "APPIUM_ADB_EXEC_TIMEOUT");
    }

    public int newCommandTimeoutSeconds() {
        return positiveIntegerSetting("appium.new.command.timeout", "APPIUM_NEW_COMMAND_TIMEOUT");
    }

    private String setting(String propertyName, String environmentName) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String propertyValue = properties.getProperty(propertyName);
        if (propertyValue == null) {
            throw new IllegalStateException("Missing configuration property: " + propertyName);
        }
        return propertyValue.trim();
    }

    private int positiveIntegerSetting(String propertyName, String environmentName) {
        String value = setting(propertyName, environmentName);
        try {
            int parsedValue = Integer.parseInt(value);
            if (parsedValue <= 0) {
                throw new IllegalStateException(propertyName + " must be greater than zero");
            }
            return parsedValue;
        } catch (NumberFormatException e) {
            throw new IllegalStateException(propertyName + " must be a positive integer", e);
        }
    }
}
