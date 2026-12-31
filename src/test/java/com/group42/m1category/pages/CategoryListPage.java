package com.group42.m1category.pages;

import com.group42.common.api.ApiResponse;
import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;
import java.util.regex.Pattern;

public class CategoryListPage extends BasePage {

    public CategoryListPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/categories");
        waitForListLoaded();
    }

    /** Opens /admin/categories with query parameters and captures the list API response. */
    public ApiResponse openWithQueryAndCaptureApiResponse(String query) {
        Response apiResponse = page.waitForResponse(
                response -> response.url().contains("/api/admin/categories?"),
                () -> page.navigate("/admin/categories?" + query));
        waitForListLoaded();
        return new ApiResponse(apiResponse.status(), apiResponse.text());
    }

    public String tableBodyText() {
        return byTestId("categories-table").locator("tbody").innerText().trim();
    }

    public String topBarBrandText() {
        return page.locator("header.admin-topbar .navbar-brand").innerText().trim();
    }

    public void search(String text) {
        byTestId("category-search").fill(text);
        byTestId("category-search-button").click();
    }

    public void filterByParent(String parentName) {
        byTestId("category-parent-filter").selectOption(new SelectOption().setLabel(parentName));
    }

    public void clickReset() {
        byTestId("category-reset-button").click();
        waitForListLoaded();
    }

    public String searchInputValue() {
        return byTestId("category-search").inputValue();
    }

    public String selectedParentLabel() {
        return byTestId("category-parent-filter").locator("option:checked").innerText().trim();
    }

    public String idSortOrder() {
        return byTestId("categories-table").locator("th[data-sort='id']").getAttribute("aria-sort");
    }

    public String currentUrl() {
        return page.url();
    }

    public String summaryText() {
        return byTestId("list-summary").innerText().trim();
    }

    public String paginationText() {
        return byTestId("pagination").innerText().trim();
    }

    public void sortByNameDescending() {
        Locator header = nameSortHeader();
        Locator button = header.locator("button");
        if (!"descending".equals(header.getAttribute("aria-sort"))) {
            button.click();
            page.waitForCondition(() -> "ascending".equals(header.getAttribute("aria-sort")));
            button.click();
            page.waitForCondition(() -> "descending".equals(header.getAttribute("aria-sort")));
        }
    }

    public void clickEdit(String categoryName) {
        row(categoryName).locator(".btn-edit").click();
    }

    public void clickDelete(String categoryName) {
        row(categoryName).locator(".btn-delete").click();
        byTestId("confirm-dialog").waitFor();
    }

    public void confirmDelete() {
        byTestId("confirm-ok").click();
    }

    public List<String> categoryNames() {
        return byTestId("categories-table").locator("tbody tr .category-name").allInnerTexts();
    }

    public List<String> parentNames() {
        return byTestId("categories-table").locator("tbody tr .category-parent").allInnerTexts();
    }

    public String parentOf(String categoryName) {
        return row(categoryName).locator(".category-parent").innerText().trim();
    }

    public String emptyMessage() {
        return byTestId("categories-empty").innerText().trim();
    }

    private Locator nameSortHeader() {
        return byTestId("categories-table").locator("th[data-sort='name']");
    }

    private Locator row(String categoryName) {
        String escaped = categoryName.replaceAll("[.*+?^${}()|\\[\\]\\\\]", "\\\\$0");
        Pattern exact = Pattern.compile("^" + escaped + "$");
        return byTestId("categories-table").locator("tbody tr")
                .filter(new Locator.FilterOptions().setHas(
                        page.locator(".category-name", new Page.LocatorOptions().setHasText(exact))));
    }

    private void waitForListLoaded() {
        page.waitForCondition(() -> !byTestId("categories-table").locator("tbody").innerText().contains("Loading"));
    }
}
