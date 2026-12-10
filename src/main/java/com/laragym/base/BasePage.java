package com.laragym.base;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void selectByVisibleText(By locator, String text) {
        WebElement element = waitForVisible(locator);
        new Select(element).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        WebElement element = waitForVisible(locator);
        new Select(element).selectByValue(value);
    }

    public String getHtml5ValidationMessage(By locator) {
        WebElement element = waitForVisible(locator);
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", element);
    }

    public String getToastText() {
        By toastLocator = By.cssSelector("[data-testid='toast'], .toast, [role='status'], [role='alert']");
        return wait.until(d -> {
            List<WebElement> toasts = d.findElements(toastLocator);
            for (WebElement toast : toasts) {
                if (toast.isDisplayed() && !toast.getText().trim().isEmpty()) {
                    return toast.getText().trim();
                }
            }
            return null;
        });
    }
    public void dismissToastIfPresent() {
        By toastCloseBtn = By.cssSelector("[data-testid='toast'] button");
        if (!driver.findElements(toastCloseBtn).isEmpty()) {
            driver.findElement(toastCloseBtn).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[data-testid='toast']")));
        }
    }
}