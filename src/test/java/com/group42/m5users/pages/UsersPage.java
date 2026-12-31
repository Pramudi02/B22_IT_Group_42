package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.List;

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

    public boolean listShown() {
        return byTestId("users-table").isVisible();
    }

    /** Usernames on this page of the list, in the order they are shown. */
    public List<String> usernames() {
        return byTestId("users-table").locator(".user-username").allInnerTexts();
    }

    public String fullName(String username) {
        return row(username).locator(".user-fullname").innerText();
    }

    public String email(String username) {
        return row(username).locator(".user-email").innerText();
    }

    public String registeredDate(String username) {
        return row(username).locator(".user-registered").innerText();
    }

    public String status(String username) {
        return badge(username).innerText();
    }

    /** CSS classes of the status badge. They give its colour. */
    public String statusClasses(String username) {
        return badge(username).getAttribute("class");
    }

    /** Texts of all buttons and links in the row. */
    public List<String> actions(String username) {
        return row(username).locator("button, a").allInnerTexts().stream().map(String::trim).toList();
    }

    public String summary() {
        return byTestId("list-summary").innerText();
    }

    private Locator badge(String username) {
        return row(username).locator(".user-status .badge");
    }

    private Locator row(String username) {
        return byTestId("users-table").locator("tbody tr").filter(new Locator.FilterOptions()
                .setHas(page.getByText(username, new Page.GetByTextOptions().setExact(true))));
    }
}
