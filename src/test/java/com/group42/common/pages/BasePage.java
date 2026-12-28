package com.group42.common.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** What every page has in common. Each page object extends this class. */
public abstract class BasePage {

    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    protected Locator byTestId(String testId) {
        return page.getByTestId(testId);
    }

    public String tabTitle() {
        return page.title();
    }

    /** Text of the success or error alert at the top of the page. */
    public String alertText() {
        return byTestId("page-alert").innerText().trim();
    }
}
