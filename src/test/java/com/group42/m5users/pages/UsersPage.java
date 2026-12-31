package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;

public class UsersPage extends BasePage {

    public UsersPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/users");
    }

    public void search(String text) {
        byTestId("user-search").fill(text);
        byTestId("user-search-button").click();
    }
}
