package com.group42.m3sales.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;

public class SalesListPage extends BasePage {

    public SalesListPage(Page page) {
        super(page);
    }

    public void open() {
        afterReload(() -> page.navigate("/admin/sales"));
    }

    /** Opens the page with values in the address, e.g. "size=101". */
    public void openWith(String query) {
        page.navigate("/admin/sales?" + query);
    }

    public void search(String text) {
        byTestId("sale-search").fill(text);
        afterReload(() -> byTestId("sale-search-button").click());
    }

    /** The list reloads on its own when the customer type changes. */
    public void chooseCustomerType(String type) {
        afterReload(() -> byTestId("sale-customer-type").selectOption(new SelectOption().setLabel(type)));
    }

    public void delete(String plant) {
        row(plant).locator(".btn-delete").click();
        byTestId("confirm-ok").click();
    }

    public List<String> plantNames() {
        return rows().locator(".sale-plant").allInnerTexts();
    }

    public List<String> customers() {
        return rows().locator(".sale-customer").allInnerTexts();
    }

    public String quantityOf(String plant) {
        return row(plant).locator(".sale-quantity").innerText();
    }

    public String totalPriceOf(String plant) {
        return row(plant).locator(".sale-total").innerText();
    }

    public String soldDateOf(String plant) {
        return row(plant).locator(".sale-date").innerText();
    }

    public String customerOf(String plant) {
        return row(plant).locator(".sale-customer").innerText();
    }

    public String soldToError() {
        return byTestId("sale-sold-to-error").innerText();
    }

    public String emptyMessage() {
        return byTestId("sales-empty").innerText();
    }

    private Locator rows() {
        return byTestId("sales-table").locator("tbody tr");
    }

    private Locator row(String plant) {
        return rows().filter(new Locator.FilterOptions().setHasText(plant));
    }

    private void afterReload(Runnable action) {
        page.waitForResponse(response -> response.url().contains("/api/admin/sales?"), action);
    }
}
