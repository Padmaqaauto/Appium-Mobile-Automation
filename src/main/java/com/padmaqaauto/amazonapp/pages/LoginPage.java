package com.padmaqaauto.amazonapp.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class LoginPage {
    private static final Duration ELEMENT_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration LOGIN_TIMEOUT = Duration.ofSeconds(30);

    private static final By ONBOARDING_SIGN_IN_BUTTON =
            AppiumBy.id("com.amazon.mShop.android.shopping:id/sign_in_button");
    private static final By TEXT_INPUT = AppiumBy.className("android.widget.EditText");
    private static final By CONTINUE_BUTTON =
            AppiumBy.xpath("//android.widget.Button[@text='Continue']");
    private static final By SIGN_IN_BUTTON =
            AppiumBy.xpath("//android.widget.Button[@text='Sign in']");
    private static final By HOME_SEARCH_HINT =
            AppiumBy.id("com.amazon.mShop.android.shopping:id/chrome_search_hint_view");
    private static final By CAPTCHA_IMAGE =
            AppiumBy.xpath("//android.widget.Image[@text='captcha']");
    private static final List<String> SECURITY_CHALLENGE_TEXT = List.of(
            "captcha",
            "verification code",
            "verify your identity",
            "security check",
            "security code",
            "one-time password"
    );

    private final AndroidDriver driver;
    private final WebDriverWait elementWait;

    public LoginPage(AndroidDriver driver) {
        this.driver = Objects.requireNonNull(driver, "AndroidDriver must not be null");
        elementWait = new WebDriverWait(driver, ELEMENT_TIMEOUT);
    }

    public void openSignIn() {
        clickWhenReady(ONBOARDING_SIGN_IN_BUTTON);
    }

    public void enterUsername(String username) {
        enterText(username);
    }

    public void continueToPassword() {
        clickWhenReady(CONTINUE_BUTTON);
    }

    public void enterPassword(String password) {
        enterText(password);
    }

    public LoginState submitCredentialsAndWait() {
        clickWhenReady(SIGN_IN_BUTTON);
        return new WebDriverWait(driver, LOGIN_TIMEOUT).until(this::findLoginState);
    }

    private void enterText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Login field value must not be blank");
        }
        elementWait.until(ExpectedConditions.visibilityOfElementLocated(TEXT_INPUT)).sendKeys(value);
    }

    private void clickWhenReady(By locator) {
        elementWait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private LoginState findLoginState(WebDriver currentDriver) {
        if (isSecurityChallengeVisible(currentDriver)) {
            return LoginState.SECURITY_CHALLENGE_REQUIRED;
        }

        return currentDriver.findElements(HOME_SEARCH_HINT).stream()
                .anyMatch(WebElement::isDisplayed)
                ? LoginState.AUTHENTICATED
                : null;
    }

    private boolean isSecurityChallengeVisible(WebDriver currentDriver) {
        if (currentDriver.findElements(CAPTCHA_IMAGE).stream().anyMatch(WebElement::isDisplayed)) {
            return true;
        }

        return currentDriver.findElements(AppiumBy.className("android.widget.TextView")).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .filter(Objects::nonNull)
                .map(text -> text.toLowerCase(Locale.ROOT))
                .anyMatch(text -> SECURITY_CHALLENGE_TEXT.stream().anyMatch(text::contains));
    }

    public enum LoginState {
        AUTHENTICATED,
        SECURITY_CHALLENGE_REQUIRED
    }
}
