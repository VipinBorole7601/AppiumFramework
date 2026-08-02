package com.company.mobile.tests.smoke;

import com.company.mobile.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SessionCreationTest extends BaseTest {
    @Test(groups = {"smoke"})
    public void shouldCreateAppiumSession() {
        Assert.assertNotNull(getDriver().getSessionId(), "Appium session was not created.");
    }
}
