package framework.stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class LoginSteps {

    @Given("user opens login page")
    public void userOpensLoginPage() {
        System.out.println("User opens login page");
        // TODO: Implement actual login page navigation
    }

    @Then("page should load")
    public void pageShouldLoad() {
        System.out.println("Page should load");
        // TODO: Implement page load verification
    }
}
