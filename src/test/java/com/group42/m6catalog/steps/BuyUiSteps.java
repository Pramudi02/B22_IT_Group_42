package com.group42.m6catalog.steps;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m6catalog.pages.AdminSalesPage;
import com.group42.m6catalog.pages.BuyPlantPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;

public class BuyUiSteps {

    private final TestData data;
    private final Page page;
    private final BuyPlantPage buyPage;
    private final AdminSalesPage salesPage;

    public BuyUiSteps(TestContext context, TestData data) {
        this.data = data;
        this.page = context.page();
        this.buyPage = new BuyPlantPage(page);
        this.salesPage = new AdminSalesPage(page);
    }

    @Given("the Buy Plant page of {string} is open")
    public void open(String plant) {
        buyPage.open(data.plantId(plant));
    }

    @When("the buy quantity is changed to {string}")
    public void enterQuantity(String quantity) {
        buyPage.enterQuantity(quantity);
    }

    @When("the purchase is confirmed")
    public void confirm() {
        buyPage.confirm();
    }

    @When("{string} is searched in the Admin Sales list")
    public void searchSales(String plant) {
        salesPage.open();
        salesPage.search(data.plantName(plant));
    }

    @Then("the total price on the Buy Plant page is {string}")
    public void totalPrice(String expected) {
        Check.eventually(page, expected, buyPage::totalPrice);
    }

    @Then("the quantity error on the Buy Plant page is {string}")
    public void quantityError(String expected) {
        Check.eventually(page, expected, buyPage::quantityError);
    }

    @Then("the Buy Plant page shows the message {string}")
    public void outOfStock(String expected) {
        Check.eventually(page, expected, buyPage::outOfStockMessage);
    }

    @Then("My Purchases opens with the message {string}")
    public void purchaseCompleted(String expected) {
        Check.eventually(page, "/client/purchases", () -> URI.create(page.url()).getPath());
        Check.eventually(page, expected, buyPage::alertText);
    }

    @Then("the Admin Sales list shows {string} with the customer {string}")
    public void saleCustomer(String plant, String customer) {
        Check.eventually(page, customer, () -> salesPage.customerOf(data.plantName(plant)));
    }
}
