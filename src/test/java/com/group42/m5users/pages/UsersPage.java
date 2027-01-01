package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.util.ArrayList;
import java.util.List;

public class UsersPage extends BasePage {

    public UsersPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/users");
    }

    public void reload() {
        page.reload();
    }

    public void search(String text) {
        byTestId("user-search").fill(text);
        byTestId("user-search-button").click();
    }

    public void chooseStatus(String option) {
        byTestId("user-status-filter").selectOption(new SelectOption().setLabel(option));
    }

    public boolean listShown() {
        return byTestId("users-table").isVisible();
    }

    /** Usernames on this page of the list, in the order they are shown. */
    public List<String> usernames() {
        return byTestId("users-table").locator(".user-username").allInnerTexts();
    }

    /** Usernames on all pages of the list, read with the Next button. */
    public List<String> usernamesOnAllPages() {
        page.waitForCondition(() -> !summary().isEmpty());
        List<String> all = new ArrayList<>(usernames());
        while (hasNextPage()) {
            nextPage();
            all.addAll(usernames());
        }
        return all;
    }

    /** Clicks Next and waits until the list shows the next page. */
    public void nextPage() {
        String before = summary();
        nextButton().click();
        page.waitForCondition(() -> !summary().equals(before));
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

    /** Texts of all status badges that have this CSS class. */
    public List<String> statusesWithClass(String cssClass) {
        return byTestId("users-table").locator(".user-status .badge." + cssClass).allInnerTexts();
    }

    /** Texts of all buttons and links in the row. */
    public List<String> actions(String username) {
        return row(username).locator("button, a").allInnerTexts().stream().map(String::trim).toList();
    }

    public String emptyMessage() {
        return byTestId("users-empty").innerText();
    }

    public String summary() {
        return byTestId("list-summary").innerText();
    }

    /** Clicks Deactivate and waits until the dialog is open, because it ignores clicks while it fades in. */
    public void clickDeactivate(String username) {
        row(username).locator(".btn-deactivate").click();
        dialog().waitFor();
        page.waitForCondition(() -> (boolean) dialog().evaluate(
                "d => d.classList.contains('show') && d.getAnimations({subtree: true}).length === 0"));
    }

    public void clickActivate(String username) {
        row(username).locator(".btn-activate").click();
    }

    public boolean dialogShown() {
        return dialog().isVisible();
    }

    public String dialogTitle() {
        return dialog().locator(".modal-title").innerText();
    }

    public String dialogMessage() {
        return byTestId("confirm-message").innerText();
    }

    /** Texts of the buttons at the bottom of the dialog. */
    public List<String> dialogButtons() {
        return dialog().locator(".modal-footer button").allInnerTexts();
    }

    /** Clicks Cancel and waits until the dialog is completely closed. */
    public void cancelDialog() {
        byTestId("confirm-cancel").click();
        page.waitForCondition(() -> page.locator(".modal-backdrop").count() == 0);
    }

    public void confirmDialog() {
        byTestId("confirm-ok").click();
    }

    private boolean hasNextPage() {
        return nextButton().count() > 0 && nextButton().isEnabled();
    }

    private Locator nextButton() {
        return byTestId("pagination").getByLabel("Next page");
    }

    private Locator dialog() {
        return byTestId("confirm-dialog");
    }

    private Locator badge(String username) {
        return row(username).locator(".user-status .badge");
    }

    private Locator row(String username) {
        return byTestId("users-table").locator("tbody tr").filter(new Locator.FilterOptions()
                .setHas(page.getByText(username, new Page.GetByTextOptions().setExact(true))));
    }
}
