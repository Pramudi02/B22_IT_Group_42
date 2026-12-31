package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;

public class DashboardPage extends BasePage {

    public DashboardPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/dashboard");
    }

    public int mainCategories() {
        return count("dashboard-main-categories");
    }

    public int subCategories() {
        return count("dashboard-sub-categories");
    }

    public int totalPlants() {
        return count("dashboard-total-plants");
    }

    public int lowStock() {
        return count("dashboard-low-stock");
    }

    private int count(String testId) {
        return Integer.parseInt(value(testId).replace(",", ""));
    }

    /** Waits for a number, because the cards show "…" until the values are loaded. */
    private String value(String testId) {
        page.waitForCondition(() -> byTestId(testId).innerText().matches(".*\\d.*"));
        return byTestId(testId).innerText().trim();
    }
}
