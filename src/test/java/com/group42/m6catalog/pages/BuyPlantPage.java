package com.group42.m6catalog.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;

public class BuyPlantPage extends BasePage {

    public BuyPlantPage(Page page) {
        super(page);
    }

    public void open(int plantId) {
        page.navigate("/client/plants/" + plantId + "/buy");
    }

    public void enterQuantity(String quantity) {
        byTestId("buy-quantity").fill(quantity);
    }

    public void confirm() {
        byTestId("confirm-purchase").click();
    }

    public String totalPrice() {
        return byTestId("buy-total-price").innerText();
    }

    public String quantityError() {
        return byTestId("buy-quantity-error").innerText();
    }

    public String outOfStockMessage() {
        return byTestId("out-of-stock-message").innerText();
    }
}
