package com.group42.common.pages;

import com.microsoft.playwright.Page;

/** The Admin App and the Client App have the same login form at different addresses. */
public class LoginPage extends BasePage {

    private final String app;

    private LoginPage(Page page, String app) {
        super(page);
        this.app = app;
    }

    public static LoginPage admin(Page page) {
        return new LoginPage(page, "admin");
    }

    public static LoginPage client(Page page) {
        return new LoginPage(page, "client");
    }

    /** Logs in and waits until the app leaves the login page. */
    public void loginAs(String username, String password) {
        page.navigate("/" + app + "/login");
        byTestId("login-username").fill(username);
        byTestId("login-password").fill(password);
        byTestId("login-submit").click();
        page.waitForURL(url -> !url.contains("/login"));
    }
}
