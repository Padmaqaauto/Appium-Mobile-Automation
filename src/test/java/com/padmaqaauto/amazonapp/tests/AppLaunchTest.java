package com.padmaqaauto.amazonapp.tests;

import com.padmaqaauto.amazonapp.base.BaseTest;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;

public class AppLaunchTest extends BaseTest {
    @Test
    public void launchesApplicationAndCreatesDriverSession() {
        assertNotNull("Appium should create a session for the application", driver.getSessionId());
    }
}
