# Appium Framework (Industrial Level) - Manual Setup Guide

This guide gives a production-grade setup for a **single Java Appium framework** that supports both **Android and iOS** using **IntelliJ IDEA**.

## 1. Target Architecture (Recommended)

1. **Language/Runner**: Java 17 + TestNG  
2. **Automation**: Appium 2 + UiAutomator2 (Android) + XCUITest (iOS)  
3. **Build**: Maven  
4. **Design**: Page Object Model + Service/Action layer + Utilities  
5. **Execution**: Local + CI (parallel support)  
6. **Reporting/Logs**: Extent Report + Log4j2 + screenshots/videos  

---

## 2. Prerequisites

## Windows (for Android)

1. Install **JDK 17**  
2. Install **IntelliJ IDEA**  
3. Install **Node.js LTS**  
4. Install **Android Studio** (SDK, Platform tools, Emulator)  
5. Add environment variables:
   - `JAVA_HOME`
   - `ANDROID_HOME`
   - `%ANDROID_HOME%\platform-tools`
   - `%ANDROID_HOME%\emulator`

## macOS (required for iOS execution)

1. Install **Xcode (latest stable)**  
2. Install **Command Line Tools**  
3. Install **CocoaPods**  
4. Install **Node.js LTS**  
5. Install **JDK 17**  
6. Install **Carthage** (if your app/toolchain requires it)

> Note: iOS automation cannot run natively on Windows. Use a Mac machine (local/remote/CI runner).

---

## 3. Install Appium 2 and Drivers

```bash
npm install -g appium
appium -v

appium driver install uiautomator2
appium driver install xcuitest

appium driver list --installed
```

Optional useful plugins:

```bash
appium plugin install images
appium plugin install execute-driver
```

---

## 4. Create Java Maven Project in IntelliJ

1. Open IntelliJ IDEA -> **New Project** -> **Maven**  
2. Set Java SDK to **17**  
3. Group ID: `com.company.mobile`  
4. Artifact ID: `appium-framework`  
5. Enable auto-import for Maven.

---

## 5. Add Maven Dependencies (`pom.xml`)

Use stable versions approved by your organization. Core dependencies:

- `io.appium:java-client`
- `org.seleniumhq.selenium:selenium-java`
- `org.testng:testng`
- `org.apache.logging.log4j:log4j-core`, `log4j-api`
- `com.aventstack:extentreports`
- `com.fasterxml.jackson.core:jackson-databind`
- `org.awaitility:awaitility` (for robust waits)
- `commons-io:commons-io`

Build plugins:

- `maven-surefire-plugin` (test execution)
- `maven-failsafe-plugin` (if separating smoke/regression/integration)

---

## 6. Recommended Project Structure

```text
appium-framework
|-- pom.xml
|-- src
|   |-- main
|   |   `-- java
|   |       `-- com.company.mobile
|   |           |-- base
|   |           |   |-- BaseTest.java
|   |           |   `-- DriverFactory.java
|   |           |-- config
|   |           |   |-- ConfigManager.java
|   |           |   `-- CapabilityFactory.java
|   |           |-- pages
|   |           |-- actions
|   |           |-- utils
|   |           |-- listeners
|   |           `-- reporting
|   `-- test
|       `-- java
|           `-- com.company.mobile.tests
|-- src/test/resources
|   |-- config
|   |   |-- qa-android.properties
|   |   `-- qa-ios.properties
|   |-- testdata
|   `-- testng.xml
|-- reports
|-- logs
`-- screenshots
```

---

## 7. Configuration Strategy

Store all env/platform data in `.properties`:

- `platformName` (`Android` / `iOS`)
- `deviceName`
- `udid`
- `platformVersion`
- `app` or `bundleId` / `appPackage` + `appActivity`
- `automationName` (`UiAutomator2` / `XCUITest`)
- `appiumServerUrl`
- `newCommandTimeout`
- `noReset`, `fullReset`

Use:

1. **Base config** (common values)  
2. **Platform-specific config** (android/ios)  
3. **Environment override** via Maven command line

Example:

```bash
mvn clean test -Dplatform=android -Denvironment=qa
mvn clean test -Dplatform=ios -Denvironment=qa
```

---

## 8. Driver Factory Pattern (Must-Have)

Implement `ThreadLocal<AppiumDriver>` for parallel safety:

1. Read runtime platform (`android` / `ios`)  
2. Build capabilities via `CapabilityFactory`  
3. Start `AndroidDriver` or `IOSDriver`  
4. Register driver in `ThreadLocal`  
5. Quit driver in `@AfterMethod`

This avoids cross-test driver collision in parallel execution.

---

## 9. Android Setup (Manual)

1. Enable Developer options + USB debugging  
2. Verify device:
   ```bash
   adb devices
   ```
3. Keep APK path accessible in framework  
4. Typical Android capabilities:
   - `platformName=Android`
   - `automationName=UiAutomator2`
   - `deviceName`
   - `udid`
   - `appPackage`
   - `appActivity`
   - `autoGrantPermissions=true`

---

## 10. iOS Setup (Manual, on macOS)

1. Accept Xcode license and open once  
2. Configure Apple signing team in Xcode  
3. Trust developer certificate on device  
4. Install and validate WebDriverAgent (WDA) through Xcode (first-time setup)  
5. Typical iOS capabilities:
   - `platformName=iOS`
   - `automationName=XCUITest`
   - `deviceName`
   - `udid`
   - `platformVersion`
   - `bundleId` (for installed app) or `app` (for .app/.ipa)
   - `xcodeOrgId`
   - `xcodeSigningId`
   - `updatedWDABundleId` (for real devices)

---

## 11. Test Design Standards (Industrial)

1. **Page Object + Action Layer**
   - Page: locators + page-specific methods
   - Action/Service: business flows (login, checkout, etc.)
2. **No hard sleeps**
   - Use explicit waits and polling
3. **Locator strategy**
   - Prefer accessibility IDs
   - Keep locators centralized per screen
4. **Assertions**
   - Clear and business-focused
5. **Retry policy**
   - Retry only known transient failures

---

## 12. Reporting, Logs, and Evidence

1. Capture screenshot on failure in `ITestListener`  
2. Generate Extent report per run  
3. Log device + session + app build metadata  
4. Keep artifacts:
   - test report
   - logs
   - screenshots
   - optional video recording

---

## 13. Parallel and Scalable Execution

1. Run TestNG in parallel (`methods` or `tests`)  
2. Separate device configs (each thread -> one device)  
3. Use dynamic Appium ports for multiple sessions  
4. Maintain a device matrix file for CI orchestration

---

## 14. CI/CD Setup (Recommended)

1. Use Jenkins/GitHub Actions/Azure DevOps pipeline  
2. Split jobs:
   - Android local/cloud farm
   - iOS macOS runner/cloud farm
3. Pipeline stages:
   - checkout
   - dependency restore (`mvn -q -DskipTests=false test`)
   - execute suite
   - publish artifacts
4. Tag tests:
   - smoke
   - sanity
   - regression

---

## 15. Security and Quality Controls

1. Do not hardcode credentials; use env variables or secret vault  
2. Keep app binaries outside Git or in release artifact storage  
3. Enforce code quality gates (Checkstyle/SpotBugs/Sonar if available)  
4. Mandatory PR review for framework changes  
5. Maintain framework versioning and release notes

---

## 16. First Run Checklist

1. Start Appium server  
2. Verify device connectivity (`adb devices` / Xcode device visibility)  
3. Run smoke suite:
   ```bash
   mvn clean test -DsuiteXmlFile=src/test/resources/testng.xml -Dplatform=android
   ```
4. Review report and logs  
5. Repeat for iOS on macOS runner

---

## 17. Common Enterprise Enhancements (Next Phase)

1. Device farm integration (BrowserStack/Sauce Labs/AWS Device Farm)  
2. Self-healing locators (carefully controlled)  
3. API + mobile hybrid validation in one test flow  
4. Metrics dashboard (pass rate, flakiness trend, duration trend)  
5. Test data service and synthetic data generation

---

## Final Outcome

You now have a manual, enterprise-grade blueprint to set up and scale a **single Java Appium framework for Android and iOS** with IntelliJ IDEA.
