package com.laragym.pages;

import com.laragym.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class SubscriptionsPage extends BasePage {

    private final By customSelectInputs = By.cssSelector("input[aria-autocomplete='list']");
    private final By dropdownOptions = By.cssSelector(".svelte-select-list .list-item, .svelte-select-list .item, [role='option']");
    private final By intervalInput = By.name("interval");
    private final By submitButton = By.cssSelector("button[type='submit']");
    private final By cancelButton = By.cssSelector("button.variant-filled-error");

    public SubscriptionsPage(WebDriver driver) {
        super(driver);
    }
    public void selectUserByName(String userName) {
        List<WebElement> selects = driver.findElements(customSelectInputs);
        WebElement userInput = selects.get(0);
        wait.until(ExpectedConditions.elementToBeClickable(userInput)).click();
        userInput.sendKeys(userName);

        By option = By.xpath("//div[contains(@class,'item') or @role='option'][contains(.,'" + userName + "')]");
        try {
            click(option);
        } catch (Exception e) {
            userInput.clear();
            userInput.sendKeys(userName);
            click(option);
        }
    }

    public void selectFirstAvailablePackage() {
        List<WebElement> selects = driver.findElements(customSelectInputs);
        selects.get(1).click();
        click(dropdownOptions);
    }

    public void selectPackageByName(String packageName) {
        List<WebElement> selects = driver.findElements(customSelectInputs);
        WebElement pkgInput = selects.get(1);
        pkgInput.click();
        pkgInput.sendKeys(packageName);
        By option = By.xpath("//div[contains(@class,'item') or @role='option'][contains(text(),'" + packageName + "')]");
        click(option);
    }

    public void enterInterval(String interval) {
        type(intervalInput, interval);
    }

    public String getIntervalValue() {
        return waitForVisible(intervalInput).getAttribute("value");
    }

    public String getIntervalValidationMessage() {
        return getHtml5ValidationMessage(intervalInput);
    }

    public void clickSubmit() {
        click(submitButton);
    }

    public void clickCancel() {
        click(cancelButton);
    }
}