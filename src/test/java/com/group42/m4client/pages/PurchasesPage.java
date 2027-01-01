package com.group42.m4client.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.List;

public class PurchasesPage extends BasePage {

    public PurchasesPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/client/purchases");
    }

    public List<String> row(int index) {
        Locator row = rows().nth(index);
        return List.of(".purchase-plant", ".purchase-quantity", ".purchase-unit-price", ".purchase-total")
                .stream().map(cell -> row.locator(cell).innerText().trim()).toList();
    }

    public String purchaseDate(String plant) {
        return rows().filter(new Locator.FilterOptions().setHasText(plant))
                .locator(".purchase-date").innerText().trim();
    }

     public String emptyMessage() {
        Locator message = byTestId("purchases-empty");
        return message.isVisible() ? message.innerText().trim() : "";
    }

    private Locator rows() {
        return page.locator("#purchases-body tr[data-id]");
    }
}
