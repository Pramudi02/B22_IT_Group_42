package com.group42.m4client.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;

public class HeaderBar extends BasePage {

    public HeaderBar(Page page) {
        super(page);
    }

    public String username() {
        return byTestId("header-username").innerText().trim();
    }

    public boolean shows(String link) {
        return byTestId("header-" + link.toLowerCase().replace(' ', '-')).isVisible();
    }
}
