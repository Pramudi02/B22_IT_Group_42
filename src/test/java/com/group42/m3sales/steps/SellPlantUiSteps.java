package com.group42.m3sales.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m3sales.api.SalesData;
import com.group42.m3sales.pages.SellPlantPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class SellPlantUiSteps {

    private final TestData data;
    private final SalesData salesData;
    private final Page page;
    private final SellPlantPage sellPage;
    private int salesBefore;

    public SellPlantUiSteps(TestContext context, TestData data, SalesData salesData) {
        this.data = data;
        this.salesData = salesData;
        this.page = context.page();
        this.sellPage = new SellPlantPage(page);
    }

    @Given("the Sell Plant page is open")
    public void open() {
        salesBefore = salesData.totalSales();
        sellPage.open();
    }

    @When("{string} is selected on the Sell Plant page")
    public void selectPlant(String plant) {
        sellPage.selectPlant(data.plantId(plant));
    }

    @When("the quantity {string} is entered on the Sell Plant page")
    public void enterQuantity(String quantity) {
        sellPage.enterQuantity(quantity);
    }

    @When("Sell is clicked on the Sell Plant page")
    public void sell() {
        sellPage.sell();
    }

    @Then("the Sell Plant page offers {string} but not {string}")
    public void offers(String included, String excluded) {
        assertTrue(offered(included));
        assertFalse(offered(excluded));
    }

    @Then("the summary on the Sell Plant page is {string}")
    public void summary(String expected) {
        Check.eventually(page, expected, sellPage::summary);
    }

    @Then("the plant error on the Sell Plant page is {string}")
    public void plantError(String expected) {
        Check.eventually(page, expected, sellPage::plantError);
    }

    @Then("the quantity error on the Sell Plant page is {string}")
    public void quantityError(String expected) {
        Check.eventually(page, expected, sellPage::quantityError);
    }

    @Then("no sale is recorded from the Sell Plant page")
    public void noSale() {
        assertEquals(salesBefore, salesData.totalSales());
    }

    private boolean offered(String plant) {
        return sellPage.plantOptions().stream().anyMatch(option -> option.startsWith(data.plantName(plant)));
    }
}
