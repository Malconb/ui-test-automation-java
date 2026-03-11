package framework.stepdefinitions;

import framework.utils.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Logger logger;
    
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.logger = Logger.getLogger(this.getClass().getSimpleName());
    }
    
    // Element interaction methods
    protected WebElement findElement(By locator) {
        try {
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            logger.info("Element found: " + locator.toString());
            return element;
        } catch (TimeoutException e) {
            logger.error("Element not found: " + locator.toString());
            throw new NoSuchElementException("Element not found: " + locator.toString(), e);
        }
    }
    
    protected List<WebElement> findElements(By locator) {
        try {
            List<WebElement> elements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
            logger.info("Found " + elements.size() + " elements: " + locator.toString());
            return elements;
        } catch (TimeoutException e) {
            logger.error("Elements not found: " + locator.toString());
            throw new NoSuchElementException("Elements not found: " + locator.toString(), e);
        }
    }
    
    protected void click(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
            logger.info("Clicked element: " + locator.toString());
        } catch (ElementClickInterceptedException e) {
            logger.error("Element not clickable: " + locator.toString());
            throw new ElementClickInterceptedException("Element not clickable: " + locator.toString(), e);
        }
    }
    
    protected void type(By locator, String text) {
        WebElement element = findElement(locator);
        element.clear();
        element.sendKeys(text);
        logger.info("Typed text '" + text + "' in element: " + locator.toString());
    }
    
    protected String getText(By locator) {
        String text = findElement(locator).getText();
        logger.info("Retrieved text from element: " + locator.toString() + " -> " + text);
        return text;
    }
    
    protected boolean isDisplayed(By locator) {
        try {
            boolean displayed = findElement(locator).isDisplayed();
            logger.info("Element displayed: " + locator.toString() + " -> " + displayed);
            return displayed;
        } catch (NoSuchElementException e) {
            logger.info("Element not displayed: " + locator.toString());
            return false;
        }
    }
    
    protected boolean isEnabled(By locator) {
        boolean enabled = findElement(locator).isEnabled();
        logger.info("Element enabled: " + locator.toString() + " -> " + enabled);
        return enabled;
    }
    
    protected void waitForElementToDisappear(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        logger.info("Element disappeared: " + locator.toString());
    }
    
    protected void waitForElementToBeVisible(By locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        logger.info("Element became visible: " + locator.toString());
    }
    
    protected void scrollToElement(By locator) {
        WebElement element = findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
        logger.info("Scrolled to element: " + locator.toString());
    }
    
    protected void selectDropdownByVisibleText(By locator, String visibleText) {
        WebElement dropdownElement = findElement(locator);
        Select dropdown = new Select(dropdownElement);
        dropdown.selectByVisibleText(visibleText);
        logger.info("Selected dropdown option '" + visibleText + "' from: " + locator.toString());
    }
    
    protected void selectDropdownByValue(By locator, String value) {
        WebElement dropdownElement = findElement(locator);
        Select dropdown = new Select(dropdownElement);
        dropdown.selectByValue(value);
        logger.info("Selected dropdown value '" + value + "' from: " + locator.toString());
    }
    
    // Navigation methods
    public void navigateTo(String url) {
        driver.get(url);
        logger.info("Navigated to: " + url);
    }
    
    public String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.info("Current URL: " + url);
        return url;
    }
    
    public String getTitle() {
        String title = driver.getTitle();
        logger.info("Page title: " + title);
        return title;
    }
    
    // Alert handling
    public void acceptAlert() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
            logger.info("Alert accepted");
        } catch (TimeoutException e) {
            logger.error("No alert present to accept");
        }
    }
    
    public void dismissAlert() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.dismiss();
            logger.info("Alert dismissed");
        } catch (TimeoutException e) {
            logger.error("No alert present to dismiss");
        }
    }
    
    public String getAlertText() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            logger.info("Alert text: " + text);
            return text;
        } catch (TimeoutException e) {
            logger.error("No alert present to get text");
            return "";
        }
    }
}
