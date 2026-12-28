package com.group42.m6catalog.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.group42.common.api.ApiResponse;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m6catalog.api.CatalogApi;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CatalogApiSteps {

    private final TestData data;
    private final CatalogApi catalog;
    private ApiResponse response;

    public CatalogApiSteps(TestContext context, TestData data) {
        this.data = data;
        this.catalog = new CatalogApi(context.api());
    }

    @Given("{int} plants named {string} exist")
    public void plantsNamed(int count, String name) {
        for (int i = 1; i <= count; i++) {
            data.createPlant(String.format("%s %02d", name, i), "5.00", 10);
        }
    }

    @When("the catalog API is called without parameters")
    public void callCatalog() {
        response = catalog.plants(Map.of());
    }

    @When("the catalog API is called with {string} set to {string}")
    public void callCatalogWith(String parameter, String value) {
        response = catalog.plants(Map.of(parameter, value));
    }

    @When("the catalog API is searched for {string}")
    public void searchCatalog(String text) {
        response = catalog.plants(Map.of("search", data.plantName(text)));
    }

    @When("the catalog API is called for the category {string}")
    public void callCatalogForCategory(String category) {
        response = catalog.plants(Map.of("categoryId", String.valueOf(data.categoryId(category))));
    }

    @When("the catalog category list is requested")
    public void callCategories() {
        response = catalog.categories();
    }

    @Then("the catalog API returns {int} plants")
    public void plantCount(int expected) {
        assertEquals(expected, response.texts("data.content", "name").size());
    }

    @Then("the catalog API returns only:")
    public void onlyThesePlants(List<String> plants) {
        List<String> expected = plants.stream().map(data::plantName).sorted().toList();
        List<String> actual = response.texts("data.content", "name").stream().sorted().toList();
        assertEquals(expected, actual);
    }

    @Then("the catalog API returns the available quantity {word}")
    public void availableQuantity(String expected) {
        assertEquals(List.of(expected), response.texts("data.content", "availableQuantity"));
    }

    @Then("the category {string} is returned with the sub-category {string}")
    public void subCategory(String main, String sub) {
        assertEquals(List.of(data.categoryName(sub)), subCategoriesOf(data.categoryName(main)));
    }

    private List<String> subCategoriesOf(String mainName) {
        List<String> names = new ArrayList<>();
        for (JsonElement element : response.find("data").getAsJsonArray()) {
            JsonObject main = element.getAsJsonObject();
            if (main.get("name").getAsString().equals(mainName)) {
                main.getAsJsonArray("subCategories")
                        .forEach(sub -> names.add(sub.getAsJsonObject().get("name").getAsString()));
            }
        }
        return names;
    }
}
