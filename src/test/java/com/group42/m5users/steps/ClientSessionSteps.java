package com.group42.m5users.steps;

import com.group42.common.pages.LoginPage;
import com.group42.common.support.Check;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.m5users.api.M5Clients;
import com.group42.m5users.pages.ClientPurchasesPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;

/** Client App in its own browser context, next to the normal page of the admin. */
public class ClientSessionSteps {

    private final TestContext context;
    private final M5Clients clients;
    private BrowserContext clientContext;
    private Page clientPage;
    private ClientPurchasesPage purchases;

    public ClientSessionSteps(TestContext context, M5Clients clients) {
        this.context = context;
        this.clients = clients;
    }

    @Given("the M5 client {string} is logged in to the Client App in a second browser context")
    public void login(String username) {
        clientContext = context.page().context().browser().newContext(new Browser.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setViewportSize(1280, 800));
        clientContext.setDefaultTimeout(Config.timeout());
        clientPage = clientContext.newPage();
        purchases = new ClientPurchasesPage(clientPage);
        LoginPage.client(clientPage).loginAs(clients.realName(username), Config.get("client.password"));
    }

    @Given("the M5 client page My Purchases is open")
    public void openPurchases() {
        purchases.open();
    }

    @When("the M5 client page is reloaded")
    public void reload() {
        purchases.reload();
    }

    @Then("the M5 client page has the address {string}")
    public void address(String expected) {
        Check.eventually(clientPage, expected, () -> URI.create(clientPage.url()).getPath());
    }

    @Then("the M5 client page shows the message {string}")
    public void message(String expected) {
        Check.eventually(clientPage, expected, purchases::loginAlert);
    }

    /** Runs before the common hook that closes Playwright. */
    @After(value = "@m5", order = 20000)
    public void closeClientContext() {
        if (clientContext != null) {
            clientContext.close();
        }
    }
}
