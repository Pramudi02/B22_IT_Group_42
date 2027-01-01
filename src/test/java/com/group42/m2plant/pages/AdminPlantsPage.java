package com.group42.m2plant.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.List;
import java.util.regex.Pattern;

/** Page object for the Admin Plant List page (/admin/plants). */
public class AdminPlantsPage extends BasePage {

    public AdminPlantsPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/plants");
    }

    public void clickAddPlant() {
        byTestId("add-plant").click();
    }

    public void search(String text) {
        byTestId("plant-search").fill(text);
        byTestId("plant-search-button").click();
    }

    public void goBack() {
        page.goBack();
    }

    public String searchInputValue() {
        return byTestId("plant-search").inputValue();
    }

    public void chooseCategory(String option) {
        byTestId("plant-category-filter").selectOption(new SelectOption().setLabel(option));
    }

    public String selectedCategoryValue() {
        return byTestId("plant-category-filter").inputValue();
    }

    public void resetFilters() {
        byTestId("plant-reset-button").click();
    }

    /** Sorts by a column ("name", "price", or "quantity") in "ascending" or "descending" order. */
    public void sortBy(String field, String direction) {
        Locator header = table().locator("th[data-sort='" + field + "']");
        Locator button = header.locator("button.sort-link");
        for (int i = 0; i < 2; i++) {
            if (direction.equals(header.getAttribute("aria-sort"))) {
                return;
            }
            button.click();
        }
    }

    public void goToPage(int pageNumber) {
        byTestId("pagination").locator("button.page-link")
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^" + pageNumber + "$")))
                .click();
    }

    public List<String> plantNames() {
        return table().locator("tbody .plant-name").allInnerTexts();
    }

    public String priceOf(String plant) {
        return row(plant).locator(".plant-price").innerText().trim();
    }

    public String quantityOf(String plant) {
        return row(plant).locator(".quantity-value").innerText().trim();
    }

    public boolean hasLowBadge(String plant) {
        return row(plant).locator(".badge-low").isVisible();
    }

    public String emptyMessage() {
        return byTestId("plants-empty").innerText().trim();
    }

    public void clickEdit(String plant) {
        row(plant).locator(".btn-edit").click();
    }

    public void clickDelete(String plant) {
        row(plant).locator(".btn-delete").click();
    }

    public void confirmDelete() {
        byTestId("confirm-ok").click();
        waitForConfirmClosed();
    }

    public void cancelDelete() {
        byTestId("confirm-cancel").click();
        waitForConfirmClosed();
    }

    private void waitForConfirmClosed() {
        byTestId("confirm-dialog").waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    private Locator table() {
        return byTestId("plants-table");
    }

    private Locator row(String plant) {
        return table().locator("tbody tr").filter(new Locator.FilterOptions().setHasText(plant));
    }
}
