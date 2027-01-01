package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;
import java.math.BigDecimal;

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

    public int totalSales() {
        return count("dashboard-total-sales");
    }

    /** Keeps the decimal places that the page shows. */
    public BigDecimal totalRevenue() {
        return new BigDecimal(value("dashboard-total-revenue"));
    }

    public int totalUsers() {
        return count("dashboard-total-users");
    }

    public int activeUsers() {
        return count("dashboard-active-users");
    }

    public int inactiveUsers() {
        return count("dashboard-inactive-users");
    }

    /** Link at the bottom of the Client Users card. */
    public void clickViewUsers() {
        byTestId("dashboard-link-users").click();
    }

    private int count(String testId) {
        return Integer.parseInt(value(testId));
    }

    /** Value without commas. Waits for a number, because the cards show "…" until the values are loaded. */
    private String value(String testId) {
        page.waitForCondition(() -> byTestId(testId).innerText().matches(".*\\d.*"));
        return byTestId(testId).innerText().trim().replace(",", "");
    }
}
