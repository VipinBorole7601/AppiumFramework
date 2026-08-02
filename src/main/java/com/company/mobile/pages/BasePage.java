package com.company.mobile.pages;

import com.company.mobile.driver.DriverManager;
import com.company.mobile.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.time.Duration;

public abstract class BasePage {
    protected final AppiumDriver driver;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
    }

    protected WebElement find(By locator) {
        return driver.findElement(locator);
    }

    protected WebElement waitForVisible(By locator, Duration timeout) {
        return WaitUtils.waitForVisible(driver, locator, timeout);
    }

    protected void tap(By locator) {
        find(locator).click();
    }

    protected void type(By locator, String value) {
        WebElement element = find(locator);
        element.clear();
        element.sendKeys(value);
    }
}
