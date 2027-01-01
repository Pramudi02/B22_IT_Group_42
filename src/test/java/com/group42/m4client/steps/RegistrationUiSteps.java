package com.group42.m4client.steps;

import com.group42.common.support.Check;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m4client.pages.RegisterPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import java.util.UUID;

public class RegistrationUiSteps {

    private final String id = UUID.randomUUID().toString().substring(0, 5);
    private final TestData data;
    private final Page page;
    private final RegisterPage register;

    public RegistrationUiSteps(TestContext context, TestData data) {
        this.data = data;
        this.page = context.page();
        this.register = new RegisterPage(page);
    }

    @Given("the client account {string} already exists")
    public void accountExists(String username) {
        data.registerClient(username);
    }

    @Given("the Registration page is open")
    public void open() {
        register.open();
    }

    @When("the Registration form is submitted with:")
    public void submit(Map<String, String> fields) {
        fields.forEach((field, value) -> register.fill(field, value == null ? "" : value.replace("{id}", id)));
        register.submit();
    }

    @When("a valid Registration form is submitted")
    public void submitValid() {
        String password = Config.get("client.password");
        submit(Map.of("Full Name", "M4 User Eight", "Email", "m4user08{id}@test.com",
                "Username", "m4_user08{id}", "Password", password, "Confirm Password", password));
    }

    @When("the Registration page address is visited")
    public void visit() {
        register.open();
    }

    @Then("the Registration page shows {string} below {string}")
    public void fieldError(String message, String field) {
        Check.eventually(page, message, () -> register.fieldError(field));
    }

    @Then("the login page shows the message {string}")
    public void loginMessage(String expected) {
        Check.eventually(page, expected, register::loginAlert);
    }
}
