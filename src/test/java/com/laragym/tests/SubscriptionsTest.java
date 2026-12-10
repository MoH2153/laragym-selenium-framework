package com.laragym.tests;

import com.laragym.pages.SubscriptionsPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class SubscriptionsTest extends BaseTest {

    private SubscriptionsPage subscriptionsPage;

    @BeforeMethod
    public void openNewSubscriptionPage() {
        driver.get(BASE_URL + "/subscriptions/new");
        subscriptionsPage = new SubscriptionsPage(driver);
    }

    @Test(priority = 1, description = "US019-TC-001: Verify creating a valid subscription with user, package, and interval")
    public void testCreateValidSubscription() {
        subscriptionsPage.selectUserByName("Admin");
        subscriptionsPage.selectFirstAvailablePackage();
        subscriptionsPage.enterInterval("1");
        subscriptionsPage.clickSubmit();

        String actualToast = subscriptionsPage.getToastText();
        Assert.assertTrue(actualToast.contains("Successfully created"),
                "Expected success toast but got: " + actualToast);
    }

    @Test(priority = 2, enabled = false, description = "US019-TC-002: Blocked by BUG-07 (Submitting subscription without User crashes the page)")
    public void testMissingUserRejected() {
        subscriptionsPage.selectFirstAvailablePackage();
        subscriptionsPage.enterInterval("1");
        subscriptionsPage.clickSubmit();

        String actualToast = subscriptionsPage.getToastText();
        Assert.assertTrue(actualToast.toLowerCase().contains("user") && actualToast.toLowerCase().contains("required"),
                "Expected user required error toast, got: " + actualToast);
    }

    @Test(priority = 3, description = "US019-TC-003: Verify creating subscription without selecting Package is rejected")
    public void testMissingPackageRejected() {
        subscriptionsPage.selectUserByName("Admin");
        subscriptionsPage.enterInterval("1");
        subscriptionsPage.clickSubmit();

        String actualToast = subscriptionsPage.getToastText();
        Assert.assertTrue(actualToast.toLowerCase().contains("package") && actualToast.toLowerCase().contains("required"),
                "Expected package required error toast, got: " + actualToast);
    }

    @Test(priority = 4, description = "US019-TC-004: Verify missing Interval is rejected by HTML5 required validation")
    public void testMissingIntervalRejected() {
        subscriptionsPage.selectUserByName("Admin");
        subscriptionsPage.selectFirstAvailablePackage();
        subscriptionsPage.clickSubmit();

        String validationMsg = subscriptionsPage.getIntervalValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Expected HTML5 required validation message on Interval field!");
    }

    @Test(priority = 5, description = "US019-TC-005: Verify Interval = 0 is rejected by HTML5 min=1 validation")
    public void testZeroIntervalRejected() {
        subscriptionsPage.selectUserByName("Admin");
        subscriptionsPage.selectFirstAvailablePackage();
        subscriptionsPage.enterInterval("0");
        subscriptionsPage.clickSubmit();

        String validationMsg = subscriptionsPage.getIntervalValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Expected HTML5 min=1 validation message when Interval is 0!");
    }

    @Test(priority = 6, description = "US019-TC-006: Verify negative Interval (-2) is rejected by HTML5 min=1 validation")
    public void testNegativeIntervalRejected() {
        subscriptionsPage.selectUserByName("Admin");
        subscriptionsPage.selectFirstAvailablePackage();
        subscriptionsPage.enterInterval("-2");
        subscriptionsPage.clickSubmit();

        String validationMsg = subscriptionsPage.getIntervalValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Expected HTML5 min=1 validation message when Interval is negative!");
    }

    @Test(priority = 7, description = "US019-TC-007: Verify non-numeric text cannot be entered in Interval field")
    public void testNonNumericIntervalRejected() {
        subscriptionsPage.enterInterval("ABC");
        Assert.assertEquals(subscriptionsPage.getIntervalValue(), "",
                "HTML5 number input should ignore non-numeric text!");
    }

    @Test(priority = 8, enabled = false, description = "US019-TC-008: Blocked by BUG-08 (Cancel button on New Subscription form is non-functional)")
    public void testCancelButtonRedirectsToList() {
        subscriptionsPage.clickCancel();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/subscriptions"));
        Assert.assertFalse(driver.getCurrentUrl().contains("/new"),
                "Expected Cancel button to navigate away from /subscriptions/new");
    }
}