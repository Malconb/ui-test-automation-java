package framework.stepdefinitions;

import framework.pages.LoginPage;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import framework.utils.Logger;

public class LoginSteps {
    private WebDriver driver;
    private LoginPage loginPage;
    private Logger logger = Logger.getLogger("LoginSteps");
    
    @Given("user opens login page")
    public void userOpensLoginPage() {
        WebDriverManager.chromedriver().setup();
        logger.info("Setting up Chrome driver");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        
        driver = new ChromeDriver(options);
        loginPage = new LoginPage(driver);
        
        loginPage.navigateTo("https://ebay.com");
        loginPage.clickSignIn();
    }
    
    @When("user enters credentials")
    public void userEntersCredentials() {
        loginPage.login("test@example.com", "password123");
        logger.info("User entered credentials");
    }
    
    @Then("page should load")
    public void pageShouldLoad() {
        logger.info("Page should load");
        // Implementation needed for this step
    }
    
    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
