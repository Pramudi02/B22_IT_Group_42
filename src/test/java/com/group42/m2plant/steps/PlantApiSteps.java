package com.group42.m2plant.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.api.ApiResponse;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m2plant.api.PlantApi;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlantApiSteps {

    private final TestData data;
    private final PlantApi plants;
    private ApiResponse response;

    public PlantApiSteps(TestContext context, TestData data) {
        this.data = data;
        this.plants = new PlantApi(context.api());
    }

    @When("the admin plants API is called without parameters")
    public void listPlants() {
        response = plants.list();
    }

    @When("the admin plants API is searched for {string}")
    public void searchPlants(String text) {
        response = plants.list(Map.of("search", data.plantName(text)));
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

    @When("the plant {string} is updated to name {string} in {string} with price {string} and quantity {string}")
    public void updatePlant(String existing, String newName, String category, String price, String quantity) {
        response = plants.update(data.plantId(existing),
                plantPayload(data.plantName(newName), data.categoryId(category), price, quantity));
    }

    @When("the plant {string} is deleted through the admin plants API")
    public void deletePlant(String plant) {
        response = plants.delete(data.plantId(plant));
    }

    @Then("the admin plants API returns only:")
    public void onlyThesePlants(List<String> expectedPlants) {
        List<String> expected = expectedPlants.stream().map(data::plantName).sorted().toList();
        List<String> actual = response.texts("data.content", "name").stream().sorted().toList();
        assertEquals(expected, actual);
    }

    @Then("the admin plants API response has the plant name {string}")
    public void responsePlantName(String plant) {
        assertEquals(data.plantName(plant), response.text("data.name"));
    }

    /** "null" in the feature leaves the field out of the body, so the API sees no value for it. */
    private Map<String, Object> plantPayload(String name, int categoryId, String price, String quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        putValue(body, "price", price);
        putValue(body, "quantity", quantity);
        return body;
    }

    private void putValue(Map<String, Object> body, String field, String value) {
        if (value.equals("null")) {
            return;
        }
        body.put(field, value.matches("^[+-]?\\d+(\\.\\d+)?$") ? new BigDecimal(value) : value);
    }
}
