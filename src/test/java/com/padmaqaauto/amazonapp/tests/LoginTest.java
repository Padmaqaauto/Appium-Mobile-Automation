package com.padmaqaauto.amazonapp.tests;

import com.padmaqaauto.amazonapp.base.BaseTest;
import com.padmaqaauto.amazonapp.pages.LoginPage;
import com.padmaqaauto.amazonapp.utils.ExcelUtil;
import org.junit.Test;

import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

public class LoginTest extends BaseTest {
    private static final String DATA_SHEET = "Data";
    private static final String DEFAULT_TEST_DATA_PATH =
            "src/test/resources/testdata/Amazon.xlsx";

    @Test
    public void signsInWithExcelCredentialsAndReachesHomeScreen() throws Exception {
        Path testDataPath = resolveTestDataPath();
        try (ExcelUtil excel = new ExcelUtil(testDataPath)) {
            String username = excel.getData(DATA_SHEET, 1, 1);
            String password = excel.getData(DATA_SHEET, 1, 2);

            LoginPage loginPage = new LoginPage(driver);
            loginPage.openSignIn();
            loginPage.enterUsername(username);
            loginPage.continueToPassword();
            loginPage.enterPassword(password);

            LoginPage.LoginState loginState = loginPage.submitCredentialsAndWait();
            assertEquals(
                    "A security challenge appeared or login did not reach the Amazon home screen",
                    LoginPage.LoginState.AUTHENTICATED,
                    loginState);
        }
    }

    private Path resolveTestDataPath() {
        String configuredPath = System.getProperty("amazon.testdata.path");
        if (configuredPath == null || configuredPath.isBlank()) {
            configuredPath = System.getenv("AMAZON_TESTDATA_PATH");
        }
        if (configuredPath == null || configuredPath.isBlank()) {
            configuredPath = DEFAULT_TEST_DATA_PATH;
        }
        return Path.of(configuredPath);
    }
}
