# Android Appium Automation

This project uses Maven's standard source layout and retains JUnit 4, which is the test framework used by the supplied implementation.

## Configuration

Edit `src/main/resources/appium.properties` or provide environment-variable overrides:

| Property | Environment variable | Existing default |
| --- | --- | --- |
| `appium.server.url` | `APPIUM_SERVER_URL` | `http://127.0.0.1:4723/wd/hub` |
| `appium.platform.name` | `ANDROID_PLATFORM_NAME` | `Android` |
| `appium.platform.version` | `ANDROID_PLATFORM_VERSION` | `15` |
| `appium.device.name` | `ANDROID_DEVICE_NAME` | `AndroidAMZ` |
| `appium.device.udid` | `ANDROID_UDID` | `emulator-5554` |
| `appium.automation.name` | `APPIUM_AUTOMATION_NAME` | `UiAutomator2` |
| `appium.app.path` | `APPIUM_APP_PATH` | No default; configure a local APK |

Set `APPIUM_APP_PATH` to an existing APK and start the Appium server before running device tests. The configured server URL is intentionally unchanged.

Run the tests with `mvn test`.

## Amazon login test data

The login test reads the `Data` sheet using Excel row 1, column A for the username and column B for the password. Place the private workbook at `src/test/resources/testdata/Amazon.xlsx`, or select another local file with `-Damazon.testdata.path=<path>` or `AMAZON_TESTDATA_PATH`. The credential workbook is ignored by Git; do not commit real credentials.

The test waits for the existing Amazon home search-hint resource ID after sign-in. If the existing CAPTCHA or visible verification markers appear, the test reports a security challenge and does not attempt to solve or bypass it.

## Continuous integration

The GitHub Actions workflow compiles production and test sources on pushes to `main` and `feature/**`, pull requests targeting `main`, and manual dispatches. It does not execute Appium device tests because those require a configured APK and an available Appium server/emulator.

## Project layout

- `src/main/java/.../config`: Appium configuration loading and validation.
- `src/main/java/.../driver`: Android driver creation and lifecycle.
- `src/main/resources`: default Appium configuration.
- `src/test/java/.../base`: shared JUnit test lifecycle.
- `src/test/java/.../tests`: JUnit test scenarios.
- `src/test/resources`: reserved for test-specific data/configuration when needed.
- `target/surefire-reports`: Maven Surefire test results.

Page objects, test-data utilities, listeners, and external reporting are intentionally omitted until application screens, test data, and reporting requirements are available.
