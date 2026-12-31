package com.group42.m3sales.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m3sales.api.SalesApi;
import com.group42.m3sales.api.SalesData;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class SalesApiSteps {

    private final TestContext context;
    private final TestData data;
    private final SalesData salesData;
    private final SalesApi sales;

    public SalesApiSteps(TestContext context, TestData data, SalesData salesData) {
        this.context = context;
        this.data = data;
        this.salesData = salesData;
        this.sales = new SalesApi(context.api());
    }

    @When("the sales API list is requested")
    public void requestList() {
        sales.sales(Map.of());
    }

    @When("the sales API list is requested with {string} set to {string}")
    public void requestListWith(String parameter, String value) {
        sales.sales(Map.of(parameter, value));
    }

    @When("the sales API list is searched for {string}")
    public void search(String text) {
        sales.sales(Map.of("search", data.plantName(text)));
    }

    @When("the sales API list is searched for {string} with the customer type {string}")
    public void searchByCustomerType(String text, String customerType) {
        sales.sales(Map.of("search", data.plantName(text), "customerType", customerType));
    }

    @When("the plants in stock are requested from the sales API")
    public void requestInStockPlants() {
        sales.inStockPlants();
    }

    @When("{int} of {string} is/are sold through the sales API")
    public void sell(int quantity, String plant) {
        sales.sell(data.plantId(plant), quantity);
    }

    @When("a sale without a plant is sent to the sales API")
    public void sellWithoutPlant() {
        sales.sell(null, 1);
    }

    @When("the sale of {string} is deleted through the sales API")
    public void delete(String plant) {
        sales.delete(salesData.saleId(plant));
    }

    @When("the sale with the ID {int} is deleted through the sales API")
    public void deleteById(int saleId) {
        sales.delete(saleId);
    }

    @Then("the sales API list contains a sale of {string}")
    public void containsSale(String plant) {
        assertTrue(listed("plantName").contains(data.plantName(plant)));
    }

    @Then("the sales API list contains only the sale of {string}")
    public void containsOnlySale(String plant) {
        assertEquals(List.of(data.plantName(plant)), listed("plantName"));
    }

    @Then("the sales API list contains only a purchase of the customer {string}")
    public void containsOnlyCustomer(String customer) {
        assertEquals(List.of(customer), listed("customer"));
    }

    @Then("the plants in stock include {string} but not {string}")
    public void inStockPlants(String included, String excluded) {
        List<String> names = context.api().lastResponse().texts("data", "name");
        assertTrue(names.contains(data.plantName(included)));
        assertFalse(names.contains(data.plantName(excluded)));
    }

    @Then("the total price of the sale in the sales API is {bigdecimal}")
    public void totalPrice(BigDecimal expected) {
        BigDecimal actual = new BigDecimal(context.api().lastResponse().text("data.totalPrice"));
        assertEquals(0, expected.compareTo(actual), "Total price was " + actual);
    }

    private List<String> listed(String field) {
        return context.api().lastResponse().texts("data.content", field);
    }
}
