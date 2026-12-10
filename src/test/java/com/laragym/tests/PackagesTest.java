package com.laragym.tests;

import com.laragym.pages.PackagesPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PackagesTest extends BaseTest {

    private PackagesPage packagesPage;

    @BeforeMethod
    public void openNewPackagePage() {
        driver.get(BASE_URL + "/packages/new");
        packagesPage = new PackagesPage(driver);
    }

    @Test(priority = 1, description = "US012-TC-008: Verify creating a package with valid numeric amount")
    public void testCreateValidPackage() {
        String pkgName = "QA_Silver_" + System.currentTimeMillis();

        packagesPage.enterName(pkgName);
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("120");
        packagesPage.selectService("Boxing");
        packagesPage.selectService("Yoga");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();

        String actualToast = packagesPage.getToastText();
        Assert.assertTrue(actualToast.contains("Successfully created"),
                "Expected success toast but got: " + actualToast);
    }

    @Test(priority = 2, description = "US012-TC-002: Verify package cannot be created without name")
    public void testMissingPackageNameRejected() {
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("50");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();

        String validationMsg = packagesPage.getNameValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Expected HTML5 required validation message on Name field!");
    }

    @Test(priority = 3, description = "US012-TC-003: Verify package name with 255 characters is accepted")
    public void testPackageName255CharsAccepted() {
        String name255 = "QA_" + "a".repeat(252);

        packagesPage.enterName(name255);
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("50");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();

        String actualToast = packagesPage.getToastText();
        Assert.assertTrue(actualToast.contains("Successfully created"),
                "Expected 255-char package name to succeed!");
    }

    @Test(priority = 4, description = "US012-TC-004: Verify package name with 256 characters is rejected")
    public void testPackageName256CharsRejected() {
        String name256 = "QA_" + "a".repeat(253);

        packagesPage.enterName(name256);
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("25");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();

        String actualToast = packagesPage.getToastText();
        Assert.assertTrue(actualToast.contains("The name must not be greater than 255 characters."),
                "Expected max length validation error toast, got: " + actualToast);
    }

    @Test(priority = 5, description = "US012-TC-006: Verify creating package without Billing Cycle is rejected")
    public void testMissingBillingCycleRejected() {
        packagesPage.enterName("QA_NoCycle_" + System.currentTimeMillis());
        packagesPage.enterAmount("50");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();

        String actualToast = packagesPage.getToastText();
        Assert.assertTrue(actualToast.contains("The cycle id field is required."),
                "Expected missing cycle error toast, got: " + actualToast);
    }

    @Test(priority = 6, description = "US012-TC-009: Verify missing package amount is rejected")
    public void testMissingAmountRejected() {
        packagesPage.enterName("QA_NoAmount_" + System.currentTimeMillis());
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();

        String validationMsg = packagesPage.getAmountValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Expected HTML5 required validation on Amount field!");
    }

    @Test(priority = 7, description = "US012-TC-010: Verify non-numeric text cannot be entered in Amount")
    public void testNonNumericAmountRejected() {
        packagesPage.enterAmount("FREE_PASS");
        Assert.assertEquals(packagesPage.getAmountValue(), "",
                "HTML5 number input should ignore non-numeric text!");
    }

    @Test(priority = 8, description = "US012-TC-019: Verify editing an existing package updates its price")
    public void testEditExistingPackage() {
        String pkgName = "QA_Edit_" + System.currentTimeMillis();

        packagesPage.enterName(pkgName);
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("100");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();
        Assert.assertTrue(packagesPage.getToastText().contains("Successfully created"));
        packagesPage.dismissToastIfPresent();

        packagesPage.clickEditForPackage(pkgName);

        packagesPage.enterAmount("150");
        packagesPage.clickSubmit();

        String updateToast = packagesPage.getToastText();
        Assert.assertTrue(updateToast.contains("Successfully updated"),
                "Expected update toast, got: " + updateToast);
    }

    @Test(priority = 9,enabled = false, description = "US012-TC-020: Verify deleting a standalone package removes it")
    public void testDeleteStandalonePackage() {
        String pkgName = "QA_Del_" + System.currentTimeMillis();

        packagesPage.enterName(pkgName);
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("20");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();
        Assert.assertTrue(packagesPage.getToastText().contains("Successfully created"));
        packagesPage.dismissToastIfPresent();
        packagesPage.clickDeleteForPackage(pkgName);

        packagesPage.clickDeleteForPackage(pkgName);
        Assert.assertTrue(packagesPage.isPackageDeletedFromTable(pkgName),
                "Expected deleted package row to disappear from table!");
    }

    @Test(priority = 10, enabled = false, description = "US012-TC-001: Blocked by BUG-06 (Decimal amount 49.99 blocked by step=1)")
    public void testDecimalAmountPackage() {
        packagesPage.enterName("QA_Gold_Monthly");
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("49.99");
        packagesPage.selectService("Boxing");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();
        Assert.assertTrue(packagesPage.getToastText().contains("Successfully created"));
    }

    @Test(priority = 11, enabled = false, description = "US012-TC-013: Blocked by BUG-02 (0 services throws Uncaught TypeError)")
    public void testZeroServicesPackage() {
        packagesPage.enterName("QA_ZeroServices");
        packagesPage.selectBillingCycle("Monthly");
        packagesPage.enterAmount("25");
        packagesPage.selectStatus("active");
        packagesPage.clickSubmit();
        Assert.assertTrue(packagesPage.getToastText().contains("Successfully created"));
    }
}