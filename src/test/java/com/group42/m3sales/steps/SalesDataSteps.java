package com.group42.m3sales.steps;

import com.group42.m3sales.api.SalesData;
import io.cucumber.java.en.Given;

/** Preconditions used by the API and the UI scenarios. */
public class SalesDataSteps {

    private final SalesData salesData;

    public SalesDataSteps(SalesData salesData) {
        this.salesData = salesData;
    }

    @Given("the admin has sold {int} of {string}")
    public void adminSale(int quantity, String plant) {
        salesData.sellAsAdmin(plant, quantity);
    }

    @Given("the admin has made {int} sales of {string}")
    public void adminSales(int count, String plant) {
        for (int i = 0; i < count; i++) {
            salesData.sellAsAdmin(plant, 1);
        }
    }

    @Given("the client {string} has bought {int} of {string}")
    public void clientPurchase(String username, int quantity, String plant) {
        salesData.buyAsClient(username, plant, quantity);
    }
}
