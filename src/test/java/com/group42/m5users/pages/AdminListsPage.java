package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.ArrayList;
import java.util.List;

/** Only what the dashboard tests need from the Admin Categories and Plants pages. */
public class AdminListsPage extends BasePage {

    public AdminListsPage(Page page) {
        super(page);
    }

    public void openCategories() {
        page.navigate("/admin/categories");
    }

    public void openPlants() {
        page.navigate("/admin/plants");
    }

    /** Parent column of all categories. A main category shows "—". */
    public List<String> categoryParents() {
        return textsOnAllPages(byTestId("categories-table").locator(".category-parent"));
    }

    public List<String> lowBadges() {
        return textsOnAllPages(byTestId("plants-table").locator(".badge-low"));
    }

    /** Reads every page of the open list with the Next button. */
    private List<String> textsOnAllPages(Locator items) {
        page.waitForCondition(() -> !summary().isEmpty());
        List<String> all = new ArrayList<>(items.allInnerTexts());
        Locator next = byTestId("pagination").getByLabel("Next page");
        while (next.count() > 0 && next.isEnabled()) {
            String before = summary();
            next.click();
            page.waitForCondition(() -> !summary().equals(before));
            all.addAll(items.allInnerTexts());
        }
        return all;
    }

    private String summary() {
        return byTestId("list-summary").innerText();
    }
}
