package com.group42.m6catalog.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Only what the catalog tests need from the Admin Sales page. */
public class AdminSalesPage extends BasePage {

    public AdminSalesPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/sales");
    }

    public void search(String plant) {
        byTestId("sale-search").fill(plant);
        byTestId("sale-search-button").click();
    }

    public String customerOf(String plant) {
        return byTestId("sales-table").locator("tbody tr")
                .filter(new Locator.FilterOptions().setHasText(plant))
                .locator(".sale-customer").innerText();
    }
}
