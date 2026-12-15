package com.padmaqaauto.amazonapp.driver;

import com.padmaqaauto.amazonapp.config.AppiumConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.util.Optional;

public final class DriverManager {
    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static AndroidDriver createDriver() {
        if (DRIVER.get() != null) {
            throw new IllegalStateException("An Appium driver is already initialized for this thread");
        }

        AppiumConfig config = new AppiumConfig();
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(config.platformName())
                .setAutomationName(config.automationName())
                .setDeviceName(config.deviceName())
                .setUdid(config.udid())
                .setApp(config.appPath());

        String platformVersion = config.platformVersion();
        if (!platformVersion.isBlank()) {
            options.setPlatformVersion(platformVersion);
        }

        AndroidDriver driver = new AndroidDriver(config.serverUrl(), options);
        DRIVER.set(driver);
        return driver;
    }

    public static AndroidDriver getDriver() {
        return Optional.ofNullable(DRIVER.get())
                .orElseThrow(() -> new IllegalStateException("Appium driver has not been initialized"));
    }

    public static void quitDriver() {
        AndroidDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }
}
