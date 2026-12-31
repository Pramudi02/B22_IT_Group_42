package com.group42.m5users.steps;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.m5users.pages.UsersPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

public class UsersUiSteps {

    private final Page page;
    private final UsersPage users;
    private List<String> allUsernames;

    public UsersUiSteps(TestContext context) {
        this.page = context.page();
        this.users = new UsersPage(page);
    }

    @When("the users page is opened from the address bar")
    public void open() {
        users.open();
    }

    @When("the user list pages are all read with the Next button")
    public void readAllPages() {
        allUsernames = users.usernamesOnAllPages();
    }

    @Then("the user list pages include {string}")
    public void pagesInclude(String username) {
        assertTrue(allUsernames.contains(username), username + " is not in " + allUsernames);
    }

    @Then("the user list pages do not include {string}")
    public void pagesDoNotInclude(String username) {
        assertFalse(allUsernames.contains(username), username + " is in " + allUsernames);
    }

    @Then("the user list is not shown on the page")
    public void listNotShown() {
        Check.eventually(page, false, users::listShown);
    }
}
