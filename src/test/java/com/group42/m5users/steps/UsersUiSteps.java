package com.group42.m5users.steps;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.m5users.pages.UsersPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class UsersUiSteps {

    private final Page page;
    private final UsersPage users;

    public UsersUiSteps(TestContext context) {
        this.page = context.page();
        this.users = new UsersPage(page);
    }

    @When("the users page is opened from the address bar")
    public void open() {
        users.open();
    }

    @Then("the user list is not shown on the page")
    public void listNotShown() {
        Check.eventually(page, false, users::listShown);
    }
}
