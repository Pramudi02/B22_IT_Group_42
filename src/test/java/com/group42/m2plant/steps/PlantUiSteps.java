package com.group42.m2plant.steps;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m2plant.pages.AdminPlantsPage;
import com.group42.m2plant.pages.PlantFormPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;
import java.util.List;

public class PlantUiSteps {

    private final TestData data;
    private final Page page;
    private final AdminPlantsPage plantsPage;
    private final PlantFormPage formPage;

    public PlantUiSteps(TestContext context, TestData data) {
        this.data = data;
        this.page = context.page();
        this.plantsPage = new AdminPlantsPage(page);
        this.formPage = new PlantFormPage(page);
    }

    @Given("the Admin Plants page is open")
    public void openPlants() {
        plantsPage.open();
    }

    @Given("the Add Plant page is open")
    public void openAddPlant() {
        formPage.openAdd();
    }

    @Given("the Edit Plant page of {string} is open")
    public void openEditPlant(String plant) {
        formPage.openEdit(data.plantId(plant));
        Check.eventually(page, data.plantName(plant), formPage::nameValue);
    }

    @When("{string} is searched in the Admin Plants list")
    public void searchPlants(String text) {
        plantsPage.search(data.plantName(text));
    }

    @When("the browser Back button is pressed on the Admin Plants list")
    public void pressBack() {
        plantsPage.goBack();
    }

    @When("Edit is clicked for {string} in the Admin Plants list")
    public void clickEdit(String plant) {
        plantsPage.clickEdit(data.plantName(plant));
    }

    @When("deleting {string} is confirmed in the Admin Plants list")
    public void deleteAndConfirm(String plant) {
        plantsPage.clickDelete(data.plantName(plant));
        plantsPage.confirmDelete();
    }

    @When("the Plant form is submitted with name {string}, category {string}, price {string} and quantity {string}")
    public void submitPlantForm(String name, String category, String price, String quantity) {
        formPage.fillName(data.plantName(name));
        formPage.selectCategory(data.categoryName(category));
        formPage.fillPrice(price);
        formPage.fillQuantity(quantity);
        formPage.save();
    }

    @When("only the price is changed to {string} on the Edit Plant page and saved")
    public void changePrice(String price) {
        formPage.fillPrice(price);
        formPage.save();
    }

    @When("only the quantity is changed to {string} on the Edit Plant page and saved")
    public void changeQuantity(String quantity) {
        formPage.fillQuantity(quantity);
        formPage.save();
    }

    @When("only the name is changed to {string} on the Edit Plant page and saved")
    public void changeName(String name) {
        formPage.fillName(data.plantName(name));
        formPage.save();
    }

    @Then("the Admin Plants list shows only:")
    public void listsOnly(List<String> plants) {
        List<String> expected = plants.stream().map(data::plantName).sorted().toList();
        Check.eventually(page, expected, () -> plantsPage.plantNames().stream().sorted().toList());
    }

    @Then("the Admin Plants list shows price {string} for {string}")
    public void priceOf(String expected, String plant) {
        String realName = data.plantName(plant);
        Check.eventually(page, true, () -> plantsPage.plantNames().contains(realName));
        Check.eventually(page, expected, () -> plantsPage.priceOf(realName));
    }

    @Then("the Admin Plants list shows quantity {string} for {string}")
    public void quantityOf(String expected, String plant) {
        String realName = data.plantName(plant);
        Check.eventually(page, true, () -> plantsPage.plantNames().contains(realName));
        Check.eventually(page, expected, () -> plantsPage.quantityOf(realName));
    }

    @Then("the Admin Plants list shows the Low badge for {string}")
    public void hasLowBadge(String plant) {
        String realName = data.plantName(plant);
        Check.eventually(page, true, () -> plantsPage.plantNames().contains(realName));
        Check.eventually(page, true, () -> plantsPage.hasLowBadge(realName));
    }

    @Then("the Admin Plants list does not show the Low badge for {string}")
    public void noLowBadge(String plant) {
        String realName = data.plantName(plant);
        Check.eventually(page, true, () -> plantsPage.plantNames().contains(realName));
        Check.eventually(page, false, () -> plantsPage.hasLowBadge(realName));
    }

    @Then("the Admin Plants search box shows {string}")
    public void searchBoxShows(String text) {
        Check.eventually(page, "/admin/plants", () -> URI.create(page.url()).getPath());
        Check.eventually(page, data.plantName(text), plantsPage::searchInputValue);
    }

    @Then("the Admin Plants page shows the alert {string}")
    public void plantsAlert(String expected) {
        Check.eventually(page, expected, plantsPage::alertText);
    }

    @Then("the Admin Plants page opens with the alert {string}")
    public void redirectedWithAlert(String expected) {
        Check.eventually(page, "/admin/plants", () -> URI.create(page.url()).getPath());
        Check.eventually(page, expected, plantsPage::alertText);
    }

    @Then("the Plant form error for {string} is {string}")
    public void formError(String field, String expected) {
        Check.eventually(page, expected, () -> formPage.fieldError(field));
    }

    @Then("the Plant form shows the name {string}")
    public void formShowsName(String plant) {
        Check.eventually(page, data.plantName(plant), formPage::nameValue);
    }
}
