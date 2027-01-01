package com.group42.m4client.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;

public class PlantDetailsPage extends BasePage {

    public PlantDetailsPage(Page page) {
        super(page);
    }

    public void open(int plantId) {
        page.navigate("/client/plants/" + plantId);
    }

    public String category() {
        return byTestId("plant-category").innerText().trim();
    }

    public String notFoundMessage() {
        return byTestId("not-found-message").innerText().trim();
    }
}
