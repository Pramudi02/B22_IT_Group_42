package com.group42.m3sales.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;
import java.util.List;

public class SellPlantPage extends BasePage {

    public SellPlantPage(Page page) {
        super(page);
    }

    /** The form appears after the plants are loaded. */
    public void open() {
        page.navigate("/admin/sales/new");
        byTestId("sell-form").waitFor();
    }

    public void selectPlant(int plantId) {
        byTestId("sell-plant-select").selectOption(String.valueOf(plantId));
    }

    public void enterQuantity(String quantity) {
        byTestId("sell-quantity").fill(quantity);
    }

    public void sell() {
        byTestId("sell-submit").click();
    }

    public List<String> plantOptions() {
        return byTestId("sell-plant-select").locator("option").allTextContents();
    }

    public String summary() {
        return byTestId("sale-summary").innerText().trim();
    }

    public String plantError() {
        return byTestId("sell-plant-error").innerText();
    }

    public String quantityError() {
        return byTestId("sell-quantity-error").innerText();
    }
}
