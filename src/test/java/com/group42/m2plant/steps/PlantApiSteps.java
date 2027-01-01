package com.group42.m2plant.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m2plant.api.PlantApi;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlantApiSteps {

    private final TestContext context;
    private final TestData data;
    private final PlantApi plants;
    private final List<Integer> rawCreatedPlantIds = new ArrayList<>();
    private ApiResponse response;
    private String lastRawName;

    public PlantApiSteps(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
        this.plants = new PlantApi(context.api());
    }

    @After("@m2")
    public void cleanUpRawPlants() {
        if (rawCreatedPlantIds.isEmpty()) {
            return;
        }
        ApiClient admin = adminClient();
        PlantApi adminPlants = new PlantApi(admin);
        rawCreatedPlantIds.forEach(adminPlants::delete);
        rawCreatedPlantIds.clear();
    }

    @Given("{int} admin test plants named {string} exist")
    public void adminPlantsExist(int count, String name) {
        for (int i = 1; i <= count; i++) {
            data.createPlant(String.format("%s %02d", name, i), "5.00", 10);
        }
    }

    @Given("a sale exists for {string}")
    public void saleExistsFor(String plant) {
        ApiResponse sale = new PlantApi(adminClient()).recordSale(data.plantId(plant), 1);
        assertEquals(201, sale.status(), "Could not create sale for test setup: " + sale.body());
    }

    @When("the admin plants API is called without parameters")
    public void listPlants() {
        response = plants.list();
    }

    @When("the admin plants API is called with {string} set to {string}")
    public void listPlantsWithParam(String parameter, String value) {
        response = plants.list(Map.of(parameter, value));
    }

    @When("the admin plants API is searched for {string}")
    public void searchPlants(String text) {
        response = plants.list(Map.of("search", data.plantName(text)));
    }

    @When("the admin plants API is searched for {string} on page {int} with size {int}")
    public void searchPlantsOnPage(String text, int pageNumber, int size) {
        response = plants.list(Map.of(
                "search", data.plantName(text),
                "page", String.valueOf(pageNumber),
                "size", String.valueOf(size)));
    }

    @When("the admin plants API is called for the category {string}")
    public void listPlantsForCategory(String category) {
        response = plants.list(Map.of("categoryId", String.valueOf(data.categoryId(category))));
    }

    @When("the plant {string} is requested from the admin plants API")
    public void getPlant(String plant) {
        response = plants.get(data.plantId(plant));
    }

    @When("the plant id {int} is requested from the admin plants API")
    public void getPlantById(int id) {
        response = plants.get(id);
    }

    @When("a plant {string} is created in {string} with price {string} and quantity {string}")
    public void createPlant(String name, String category, String price, String quantity) {
        response = plants.create(plantPayload(data.plantName(name), data.categoryId(category), price, quantity));
    }

    @When("a plant with raw name {string} is created in {string} with price {string} and quantity {string}")
    public void createPlantWithRawName(String name, String category, String price, String quantity) {
        response = plants.create(plantPayload(name, data.categoryId(category), price, quantity));
        trackIfCreated(response);
    }

    @When("a plant with a {int}-character name is created in {string} with price {string} and quantity {string}")
    public void createPlantWithLength(int length, String category, String price, String quantity) {
        String name = uniqueNameOfLength(length);
        lastRawName = name;
        response = plants.create(plantPayload(name, data.categoryId(category), price, quantity));
        if (length < 7) {
            trackIfCreated(response);
        }
    }

    @When("a plant {string} is created with category id {int}, price {string} and quantity {string}")
    public void createPlantWithCategoryId(String name, int categoryId, String price, String quantity) {
        response = plants.create(plantPayload(data.plantName(name), categoryId, price, quantity));
    }

    @When("the plant {string} is updated to name {string} in {string} with price {string} and quantity {string}")
    public void updatePlant(String existing, String newName, String category, String price, String quantity) {
        response = plants.update(data.plantId(existing),
                plantPayload(data.plantName(newName), data.categoryId(category), price, quantity));
    }

    @When("the plant id {int} is updated to name {string} in {string} with price {string} and quantity {string}")
    public void updatePlantById(int id, String newName, String category, String price, String quantity) {
        response = plants.update(id,
                plantPayload(data.plantName(newName), data.categoryId(category), price, quantity));
    }

    @When("the plant {string} is deleted through the admin plants API")
    public void deletePlant(String plant) {
        response = plants.delete(data.plantId(plant));
    }

    @When("the plant id {int} is deleted through the admin plants API")
    public void deletePlantById(int id) {
        response = plants.delete(id);
    }

    @When("the in-stock plants list is requested from the admin plants API")
    public void inStockPlants() {
        response = plants.inStock();
    }

    @Then("the admin plants API returns {int} plant(s)")
    public void plantCount(int expected) {
        assertEquals(expected, response.texts("data.content", "name").size());
    }

    @Then("the admin plants API returns only:")
    public void onlyThesePlants(List<String> expectedPlants) {
        List<String> expected = expectedPlants.stream().map(data::plantName).sorted().toList();
        List<String> actual = response.texts("data.content", "name").stream().sorted().toList();
        assertEquals(expected, actual);
    }

    @Then("the admin plants API response has the category {string} and parent {string}")
    public void responseCategories(String sub, String main) {
        assertEquals(data.categoryName(sub), response.text("data.categoryName"));
        assertEquals(data.categoryName(main), response.text("data.parentCategoryName"));
    }

    @Then("the admin plants API response has the created plant name")
    public void responseCreatedRawName() {
        assertEquals(lastRawName, response.text("data.name"));
    }

    @Then("the admin plants in-stock list includes {string} with stock {int}")
    public void inStockIncludes(String plant, int stock) {
        String realName = data.plantName(plant);
        String expectedLabel = realName + " (Stock: " + stock + ")";
        JsonObject match = findInStockByName(realName);
        assertTrue(match != null, "Expected in-stock list to contain " + realName + ": " + response.body());
        assertEquals(expectedLabel, match.get("label").getAsString());
    }

    @Then("the admin plants in-stock list does not include {string}")
    public void inStockExcludes(String plant) {
        String realName = data.plantName(plant);
        assertFalse(findInStockByName(realName) != null,
                "Expected in-stock list to exclude " + realName + ": " + response.body());
    }

    private JsonObject findInStockByName(String realName) {
        for (JsonElement element : response.find("data").getAsJsonArray()) {
            JsonObject item = element.getAsJsonObject();
            if (realName.equals(item.get("name").getAsString())) {
                return item;
            }
        }
        return null;
    }

    private Map<String, Object> plantPayload(String name, int categoryId, String price, String quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        body.put("price", parseNumberOrText(price));
        body.put("quantity", parseNumberOrText(quantity));
        return body;
    }

    private Object parseNumberOrText(String value) {
        if (value.matches("^[+-]?\\d+(\\.\\d+)?$")) {
            return new BigDecimal(value);
        }
        return value;
    }

    private String uniqueNameOfLength(int length) {
        if (length >= 7) {
            String base = data.plantName("m2");
            return base + "x".repeat(length - base.length());
        }
        // Short boundary names cannot carry the 5-char scenario id, so they are cleaned up by @After.
        String suffix = UUID.randomUUID().toString().replace("-", "");
        return ("z" + suffix).substring(0, length);
    }

    private void trackIfCreated(ApiResponse apiResponse) {
        if (apiResponse.status() == 201) {
            rawCreatedPlantIds.add(apiResponse.number("data.id"));
        }
    }

    private ApiClient adminClient() {
        ApiClient admin = context.newApiClient();
        ApiResponse login = new AuthApi(admin)
                .adminLogin(Config.get("admin.username"), Config.get("admin.password"));
        assertEquals(200, login.status(), "Admin login failed: " + login.body());
        admin.useToken(login.text("data.token"));
        return admin;
    }
}
