package com.padmaqaauto.amazonapp.base;

import com.padmaqaauto.amazonapp.driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.junit.After;
import org.junit.Before;

public abstract class BaseTest {
    protected AndroidDriver driver;

    @Before
    public void setUp() {
        driver = DriverManager.createDriver();
    }

    @After
    public void tearDown() {
        try {
            DriverManager.quitDriver();
        } finally {
            driver = null;
        }
    }
}
