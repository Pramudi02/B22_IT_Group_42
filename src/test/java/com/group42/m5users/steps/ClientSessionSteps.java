package com.group42.m5users.steps;

import com.group42.common.pages.LoginPage;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.m5users.api.M5Clients;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;

/** Client App in its own browser context, next to the normal page of the admin. */
public class ClientSessionSteps {

    private final TestContext context;
    private final M5Clients clients;
    private BrowserContext clientContext;
    private Page clientPage;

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
        LoginPage.client(clientPage).loginAs(clients.realName(username), Config.get("client.password"));
    }

    /** Runs before the common hook that closes Playwright. */
    @After(value = "@m5", order = 20000)
    public void closeClientContext() {
        if (clientContext != null) {
            clientContext.close();
        }
    }
}
