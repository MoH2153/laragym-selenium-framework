package com.laragym.pages;

import com.laragym.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class PackagesPage extends BasePage {

    private final By nameInput = By.name("name");
    private final By amountInput = By.name("amount");
    private final By statusSelect = By.name("status");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By customSelectInputs = By.cssSelector("input[aria-autocomplete='list']");
    private final By tableCellLocator = By.cssSelector("table tbody tr td");
    private final By paginatorSelect = By.cssSelector(".paginator select, select");
    private final By pageHeaderTitle = By.cssSelector("header h3");

    public PackagesPage(WebDriver driver) {
        super(driver);
    }

    public void enterName(String name) {
        type(nameInput, name);
    }

    public void selectBillingCycle(String cycleName) {
        List<WebElement> selects = driver.findElements(customSelectInputs);
        WebElement cycleInput = selects.get(0);
        cycleInput.click();
        cycleInput.sendKeys(cycleName);
        By option = By.xpath("//div[contains(@class,'item') or @role='option'][contains(text(),'" + cycleName + "')]");
        click(option);
    }

    public void enterAmount(String amount) {
        type(amountInput, amount);
    }

    public void selectService(String serviceName) {
        List<WebElement> selects = driver.findElements(customSelectInputs);
        WebElement serviceInput = selects.get(1);
        serviceInput.click();
        serviceInput.sendKeys(serviceName);
        By option = By.xpath("//div[contains(@class,'item') or @role='option'][contains(text(),'" + serviceName + "')]");
        click(option);
    }

    public void selectStatus(String statusValue) {
        selectByValue(statusSelect, statusValue);
    }

    public void clickSubmit() {
        click(submitButton);
    }

    public String getAmountValue() {
        return waitForVisible(amountInput).getAttribute("value");
    }

    public String getNameValidationMessage() {
        return getHtml5ValidationMessage(nameInput);
    }

    public String getAmountValidationMessage() {
        return getHtml5ValidationMessage(amountInput);
    }

    public void navigateToPackageInTable(String packageName) {
        wait.until(ExpectedConditions.urlContains("/packages"));
        waitForVisible(tableCellLocator);

        List<WebElement> selects = driver.findElements(paginatorSelect);
        if (!selects.isEmpty()) {
            Select select = new Select(selects.get(0));
            select.selectByIndex(select.getOptions().size() - 1);
        }

        By targetRow = By.xpath("//tr[contains(.,'" + packageName + "')]");
        waitForVisible(targetRow);
    }

    public void clickEditForPackage(String packageName) {
        navigateToPackageInTable(packageName);
        By editBtn = By.xpath("//tr[contains(.,'" + packageName + "')]//button[contains(@class,'variant-filled-primary')]");
        click(editBtn);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(pageHeaderTitle, "Edit Package"));
        wait.until(d -> !d.findElement(amountInput).getAttribute("value").isEmpty());
    }

    public void clickDeleteForPackage(String packageName) {
        navigateToPackageInTable(packageName);
        By deleteBtn = By.xpath("//tr[contains(.,'" + packageName + "')]//button[contains(@class,'variant-filled-error')]");
        click(deleteBtn);
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    public boolean isPackageDeletedFromTable(String packageName) {
        By targetRow = By.xpath("//tr[contains(.,'" + packageName + "')]");
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(targetRow));
    }
}