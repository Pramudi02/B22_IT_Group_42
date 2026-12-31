package com.group42.m3sales.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Only what the sales tests need from the Admin Plants page. */
public class AdminPlantsPage extends BasePage {

    public AdminPlantsPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/plants");
    }

    public void search(String plant) {
        byTestId("plant-search").fill(plant);
        byTestId("plant-search-button").click();
    }

    public String stockOf(String plant) {
        return byTestId("plants-table").locator("tbody tr")
                .filter(new Locator.FilterOptions().setHasText(plant))
                .locator(".quantity-value").innerText();
    }
}
