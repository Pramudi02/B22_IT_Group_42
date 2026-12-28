package com.group42.m6catalog.steps;

import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m6catalog.api.PurchaseApi;
import io.cucumber.java.en.When;
import java.math.BigDecimal;

public class BuyApiSteps {

    private final TestData data;
    private final PurchaseApi purchases;

    public BuyApiSteps(TestContext context, TestData data) {
        this.data = data;
        this.purchases = new PurchaseApi(context.api());
    }

    @When("the buy info of {string} is requested")
    public void buyInfo(String plant) {
        purchases.buyInfo(data.plantId(plant));
    }

    @When("{bigdecimal} of {string} is/are bought through the API")
    public void buy(BigDecimal quantity, String plant) {
        purchases.buy(data.plantId(plant), quantity);
    }
}
