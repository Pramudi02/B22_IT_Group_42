package com.group42.m4client.steps;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m4client.pages.PlantDetailsPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class PlantDetailsUiSteps {

    private final TestData data;
    private final Page page;
    private final PlantDetailsPage details;

    public PlantDetailsUiSteps(TestContext context, TestData data) {
        this.data = data;
        this.page = context.page();
        this.details = new PlantDetailsPage(page);
    }

    @When("the details of {string} are opened")
    public void open(String plant) {
        details.open(data.plantId(plant));
    }

    @When("the details of plant id {int} are opened")
    public void openById(int id) {
        details.open(id);
    }

    @Then("the Plant Details page shows the category {string} under {string}")
    public void category(String sub, String main) {
        Check.eventually(page, data.categoryName(main) + " > " + data.categoryName(sub), details::category);
    }

    @Then("the Plant Details page says {string}")
    public void notFound(String expected) {
        Check.eventually(page, expected, details::notFoundMessage);
    }
}
