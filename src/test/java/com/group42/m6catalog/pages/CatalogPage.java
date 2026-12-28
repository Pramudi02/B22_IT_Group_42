package com.group42.m6catalog.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;

public class CatalogPage extends BasePage {

    public CatalogPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/client/plants");
    }

    public void search(String text) {
        byTestId("catalog-search").fill(text);
        byTestId("catalog-search-button").click();
    }

    public void chooseCategory(String option) {
        byTestId("catalog-category-filter").selectOption(new SelectOption().setLabel(option));
    }

    public void sortBy(String option) {
        byTestId("catalog-sort").selectOption(new SelectOption().setLabel(option));
    }

    public void openDetails(String plant) {
        card(plant).locator(".plant-name").click();
    }

    /** Names on the cards, in the order they are shown. */
    public List<String> plantNames() {
        return byTestId("plant-grid").locator(".plant-name").allInnerTexts();
    }

    public String stockBadge(String plant) {
        return card(plant).locator(".stock-badge").innerText();
    }

    public boolean buyDisabled(String plant) {
        return card(plant).locator(".btn-buy").isDisabled();
    }

    public String emptyMessage() {
        return byTestId("catalog-empty").innerText();
    }

    private Locator card(String plant) {
        return page.locator(".plant-card").filter(new Locator.FilterOptions().setHasText(plant));
    }
}
