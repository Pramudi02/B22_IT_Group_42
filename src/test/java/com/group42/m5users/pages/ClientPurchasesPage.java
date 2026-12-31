package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;

/** Only what the user tests need from My Purchases. */
public class ClientPurchasesPage extends BasePage {

    public ClientPurchasesPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/client/purchases");
    }

    public void reload() {
        page.reload();
    }

    /** Message on the login page, where a client without a valid session is sent. */
    public String loginAlert() {
        return byTestId("login-alert").innerText().trim();
    }
}
