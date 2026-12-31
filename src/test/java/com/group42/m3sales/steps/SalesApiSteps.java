package com.group42.m3sales.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m3sales.api.SalesApi;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;

public class SalesApiSteps {

    private final TestContext context;
    private final TestData data;
    private final SalesApi sales;

    public SalesApiSteps(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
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

    @Then("the sales API list contains a sale of {string}")
    public void containsSale(String plant) {
        assertTrue(listed("plantName").contains(data.plantName(plant)));
    }

    @Then("the sales API list contains only the sale of {string}")
    public void containsOnlySale(String plant) {
        assertEquals(List.of(data.plantName(plant)), listed("plantName"));
    }

    private List<String> listed(String field) {
        return context.api().lastResponse().texts("data.content", field);
    }
}
