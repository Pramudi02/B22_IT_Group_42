package com.group42.m2plant.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

/** Page object for the Add / Edit Plant page (/admin/plants/add and /admin/plants/edit/{id}). */
public class PlantFormPage extends BasePage {

    public PlantFormPage(Page page) {
        super(page);
    }

    public void openAdd() {
        page.navigate("/admin/plants/add");
    }

    public void openEdit(int plantId) {
        page.navigate("/admin/plants/edit/" + plantId);
    }

    public void fillName(String name) {
        byTestId("plant-name").fill(name);
    }

    public String nameValue() {
        return byTestId("plant-name").inputValue();
    }

    public void selectCategory(String subCategoryLabel) {
        byTestId("plant-category").selectOption(new SelectOption().setLabel(subCategoryLabel));
    }

    public void fillPrice(String price) {
        byTestId("plant-price").fill(price);
    }

    public void fillQuantity(String quantity) {
        byTestId("plant-quantity").fill(quantity);
    }

    public void save() {
        byTestId("plant-save").click();
    }

    public void cancel() {
        byTestId("plant-cancel").click();
    }

    public String fieldError(String field) {
        String testId = switch (field) {
            case "name" -> "plant-name-error";
            case "categoryId", "category" -> "plant-category-error";
            case "price" -> "plant-price-error";
            case "quantity" -> "plant-quantity-error";
            default -> throw new IllegalArgumentException("Unknown plant form field: " + field);
        };
        return byTestId(testId).count() == 0 ? "" : byTestId(testId).innerText().trim();
    }

    public String notFoundMessage() {
        return byTestId("plant-not-found").innerText().trim();
    }

    public boolean backToPlantsVisible() {
        return byTestId("back-to-plants").isVisible();
    }
}
