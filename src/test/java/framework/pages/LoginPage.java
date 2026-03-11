package framework.pages;

import framework.stepdefinitions.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    
    // Locators
    private By signInButton = By.xpath("//a[contains(text(), 'Sign in')]");
    private By emailInput = By.id("userid");
    private By passwordInput = By.id("pass");
    private By continueButton = By.id("signin-continue-btn");
    private By submitButton = By.id("sgnBt");
    private By errorMessage = By.xpath("//div[contains(@class, 'error-message')]");
    private By welcomeMessage = By.xpath("//h1[contains(text(), 'Welcome')]");
    
    public LoginPage(WebDriver driver) {
        super(driver);
    }
    
    public void clickSignIn() {
        click(signInButton);
    }
    
    public void enterEmail(String email) {
        type(emailInput, email);
    }
    
    public void clickContinue() {
        click(continueButton);
    }
    
    public void enterPassword(String password) {
        type(passwordInput, password);
    }
    
    public void clickSubmit() {
        click(submitButton);
    }
    
    public boolean isSignInButtonDisplayed() {
        return isDisplayed(signInButton);
    }
    
    public boolean isEmailInputDisplayed() {
        return isDisplayed(emailInput);
    }
    
    public boolean isPasswordInputDisplayed() {
        return isDisplayed(passwordInput);
    }
    
    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }
    
    public String getErrorMessage() {
        return getText(errorMessage);
    }
    
    public boolean isWelcomeMessageDisplayed() {
        return isDisplayed(welcomeMessage);
    }
    
    public String getWelcomeMessage() {
        return getText(welcomeMessage);
    }
    
    public void login(String email, String password) {
        clickSignIn();
        waitForElementToBeVisible(emailInput);
        enterEmail(email);
        clickContinue();
        waitForElementToBeVisible(passwordInput);
        enterPassword(password);
        clickSubmit();
    }
}
