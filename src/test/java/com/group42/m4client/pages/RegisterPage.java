package com.group42.m4client.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class RegisterPage extends BasePage {

    public RegisterPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/client/register");
    }

    public void fill(String field, String value) {
        byTestId("register-" + slug(field)).fill(value);
    }

    public void submit() {
        byTestId("register-submit").click();
    }

    public String fieldError(String field) {
        Locator error = byTestId("register-" + slug(field) + "-error");
        return error.isVisible() ? error.innerText().trim() : "";
    }

    public String loginAlert() {
        Locator alert = byTestId("login-alert");
        return alert.isVisible() ? alert.locator(".alert-text").innerText().trim() : "";
    }

    private String slug(String field) {
        return field.toLowerCase().replace(' ', '-');
    }
}
