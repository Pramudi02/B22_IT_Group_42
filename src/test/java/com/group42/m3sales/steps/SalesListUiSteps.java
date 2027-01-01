package com.group42.m3sales.steps;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m3sales.api.SalesData;
import com.group42.m3sales.pages.AdminPlantsPage;
import com.group42.m3sales.pages.SalesListPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class SalesListUiSteps {

    private static final DateTimeFormatter SRI_LANKA_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.UK).withZone(ZoneId.of("Asia/Colombo"));

    private final TestData data;
    private final SalesData salesData;
    private final Page page;
    private final SalesListPage salesPage;
    private final AdminPlantsPage plantsPage;

    public SalesListUiSteps(TestContext context, TestData data, SalesData salesData) {
        this.data = data;
        this.salesData = salesData;
        this.page = context.page();
        this.salesPage = new SalesListPage(page);
        this.plantsPage = new AdminPlantsPage(page);
    }

    @Given("the Sales page is open")
    public void open() {
        salesPage.open();
    }

    @When("the Sales page is opened with {string} in the address")
    public void openWith(String query) {
        salesPage.openWith(query);
    }

    @When("{string} is searched on the Sales page")
    public void search(String text) {
        salesPage.search(data.plantName(text));
    }

    @When("the customer type {string} is chosen on the Sales page")
    public void chooseCustomerType(String type) {
        salesPage.chooseCustomerType(type);
    }

    @When("the sale of {string} is deleted and confirmed on the Sales page")
    public void delete(String plant) {
        salesPage.delete(data.plantName(plant));
    }

    @Then("the Sales page shows {string} with quantity {string}, total price {string} and customer {string}")
    public void saleDetails(String plant, String quantity, String total, String customer) {
        String name = data.plantName(plant);
        Check.eventually(page, List.of(quantity, total, customer), () -> List.of(
                salesPage.quantityOf(name), salesPage.totalPriceOf(name), salesPage.customerOf(name)));
    }

    @Then("the Sales page shows the sold date of {string} in Sri Lanka time")
    public void soldDate(String plant) {
        String expected = SRI_LANKA_TIME.format(salesData.soldDate(plant));
        Check.eventually(page, expected, () -> salesPage.soldDateOf(data.plantName(plant)));
    }

    @Then("the Sales page lists only the sale of {string}")
    public void listsOnly(String plant) {
        Check.eventually(page, List.of(data.plantName(plant)), salesPage::plantNames);
    }

    @Then("the Sales page lists only a sale to {string}")
    public void listsOnlyCustomer(String customer) {
        Check.eventually(page, List.of(customer), salesPage::customers);
    }

    @Then("the Sales page lists in this order:")
    public void listsInOrder(List<String> plants) {
        Check.eventually(page, plants.stream().map(data::plantName).toList(), salesPage::plantNames);
    }

    @Then("the Sales page lists a sale of {string}")
    public void listsSale(String plant) {
        Check.eventually(page, true, () -> salesPage.plantNames().contains(data.plantName(plant)));
    }

    @Then("the Sales page lists {int} sales")
    public void listsCount(int expected) {
        Check.eventually(page, expected, () -> salesPage.plantNames().size());
    }

    @Then("the Sold to error on the Sales page is {string}")
    public void soldToError(String expected) {
        Check.eventually(page, expected, salesPage::soldToError);
    }

    @Then("the Sales page is empty with the message {string}")
    public void empty(String expected) {
        Check.eventually(page, expected, salesPage::emptyMessage);
        Check.eventually(page, List.of(), salesPage::plantNames);
    }

    @Then("the Sales page shows the message {string}")
    public void message(String expected) {
        Check.eventually(page, expected, salesPage::alertText);
    }

    @Then("the Admin Plants page shows the stock {string} for the sold plant {string}")
    public void stock(String expected, String plant) {
        plantsPage.open();
        plantsPage.search(data.plantName(plant));
        Check.eventually(page, expected, () -> plantsPage.stockOf(data.plantName(plant)));
    }
}
