package com.group42.m3sales.steps;

import com.group42.common.support.TestContext;
import com.group42.m3sales.api.SalesApi;
import io.cucumber.java.en.When;
import java.util.Map;

public class SalesApiSteps {

    private final SalesApi sales;

    public SalesApiSteps(TestContext context) {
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
}
