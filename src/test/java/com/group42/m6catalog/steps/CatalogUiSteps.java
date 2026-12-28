package com.group42.m6catalog.steps;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m6catalog.pages.CatalogPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;
import java.util.List;

public class CatalogUiSteps {

    private final TestData data;
    private final Page page;
    private final CatalogPage catalog;

    public CatalogUiSteps(TestContext context, TestData data) {
        this.data = data;
        this.page = context.page();
        this.catalog = new CatalogPage(page);
    }

    @Given("the Plant Catalog is open")
    public void open() {
        catalog.open();
    }

    @When("{string} is searched in the catalog")
    public void search(String text) {
        catalog.search(data.plantName(text));
    }

    @When("all plants of the main category {string} are chosen in the catalog")
    public void chooseMainCategory(String category) {
        catalog.chooseCategory("All " + data.categoryName(category));
    }

    @When("the catalog is sorted by {string}")
    public void sortBy(String option) {
        catalog.sortBy(option);
    }

    @When("{string} is clicked in the catalog")
    public void openDetails(String plant) {
        catalog.openDetails(data.plantName(plant));
    }

    @Then("the catalog lists only:")
    public void listsOnly(List<String> plants) {
        List<String> expected = plants.stream().map(data::plantName).sorted().toList();
        Check.eventually(page, expected, () -> catalog.plantNames().stream().sorted().toList());
    }

    @Then("the catalog lists in this order:")
    public void listsInOrder(List<String> plants) {
        Check.eventually(page, plants.stream().map(data::plantName).toList(), catalog::plantNames);
    }

    @Then("the catalog badge of {string} is {string}")
    public void badge(String plant, String expected) {
        Check.eventually(page, expected, () -> catalog.stockBadge(data.plantName(plant)));
    }

    @Then("the catalog Buy button of {string} is disabled")
    public void buyDisabled(String plant) {
        Check.eventually(page, true, () -> catalog.buyDisabled(data.plantName(plant)));
    }

    @Then("the catalog shows the message {string}")
    public void emptyMessage(String expected) {
        Check.eventually(page, expected, catalog::emptyMessage);
    }

    @Then("the Plant Details page of {string} opens")
    public void detailsOpen(String plant) {
        Check.eventually(page, "/client/plants/" + data.plantId(plant), () -> URI.create(page.url()).getPath());
        Check.eventually(page, data.plantName(plant) + " | QA Training App", catalog::tabTitle);
    }
}
