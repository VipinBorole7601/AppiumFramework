# Appium Framework Setup (Android + iOS)

Done — this project is scaffolded as an industrial-grade Appium Java framework for both Android and iOS.

## What is in place

- Maven + Java 17 + TestNG setup in `pom.xml`
- Core framework packages in `src\main\java\com\company\mobile\`:
  - `config` (`FrameworkConfig`, `CapabilityFactory`)
  - `driver` (`DriverManager`, `DriverFactory`)
  - `pages` (`BasePage`)
  - `utils` (`WaitUtils`, `ScreenshotUtils`)
  - `listeners` (`TestListener`)
  - `reporting` (`ExtentReportManager`)
- Test scaffold in `src\test\java\com\company\mobile\`:
  - `base\BaseTest`
  - `tests\smoke\SessionCreationTest`
- Runtime resources:
  - `src\test\resources\config\qa-android.properties`
  - `src\test\resources\config\qa-ios.properties`
  - `src\test\resources\testng.xml`
  - `src\test\resources\log4j2.xml`
- Artifact folders:
  - `reports\`
  - `logs\`
  - `screenshots\`

## How to run

Update app/device values in:

- `src\test\resources\config\qa-android.properties`
- `src\test\resources\config\qa-ios.properties`

Then run:

```bat
mvn clean test -Dplatform=android -Denvironment=qa
mvn clean test -Dplatform=ios -Denvironment=qa
```

