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
    }

    @When("the Edit Plant page for id {int} is opened")
    public void openEditPlantById(int id) {
        formPage.openEdit(id);
    }

    @When("{string} is searched in the Admin Plants list")
    public void searchPlants(String text) {
        plantsPage.search(data.plantName(text));
    }

    @When("all plants of the main category {string} are chosen in the Admin Plants list")
    public void chooseMainCategory(String category) {
        plantsPage.chooseCategory("All " + data.categoryName(category));
    }

    @When("the Admin Plants list is sorted by {string} {string}")
    public void sortBy(String field, String direction) {
        plantsPage.sortBy(field, direction);
    }

    @When("the Admin Plants filters are reset")
    public void resetFilters() {
        plantsPage.resetFilters();
    }

    @When("page {int} is selected in the Admin Plants list")
    public void selectPage(int pageNumber) {
        plantsPage.goToPage(pageNumber);
    }

    @When("Edit is clicked for {string} in the Admin Plants list")
    public void clickEdit(String plant) {
        plantsPage.clickEdit(data.plantName(plant));
    }

    @When("deleting {string} is started and cancelled in the Admin Plants list")
    public void deleteAndCancel(String plant) {
        plantsPage.clickDelete(data.plantName(plant));
        plantsPage.cancelDelete();
    }

    @When("deleting {string} is confirmed in the Admin Plants list")
    public void deleteAndConfirm(String plant) {
        plantsPage.clickDelete(data.plantName(plant));
        plantsPage.confirmDelete();
    }

    @When("the Plant form is submitted with name {string}, category {string}, price {string} and quantity {string}")
    public void submitPlantForm(String name, String category, String price, String quantity) {
        formPage.fillName(name.isEmpty() ? "" : data.plantName(name));
        if (!category.isEmpty()) {
            formPage.selectCategory(data.categoryName(category));
        }
        formPage.fillPrice(price);
        formPage.fillQuantity(quantity);
        formPage.save();
    }

    @When("the Plant form is submitted with raw name {string}, category {string}, price {string} and quantity {string}")
    public void submitPlantFormWithRawName(String name, String category, String price, String quantity) {
        formPage.fillName(name);
        if (!category.isEmpty()) {
            formPage.selectCategory(data.categoryName(category));
        }
        formPage.fillPrice(price);
        formPage.fillQuantity(quantity);
        formPage.save();
    }

    @When("the Plant form is updated to name {string}, price {string} and quantity {string} and saved")
    public void updatePlantForm(String name, String price, String quantity) {
        formPage.fillName(data.plantName(name));
        formPage.fillPrice(price);
        formPage.fillQuantity(quantity);
        formPage.save();
    }

    @Then("the Admin Plants list shows only:")
    public void listsOnly(List<String> plants) {
        List<String> expected = plants.stream().map(data::plantName).sorted().toList();
        Check.eventually(page, expected, () -> plantsPage.plantNames().stream().sorted().toList());
    }

    @Then("the Admin Plants list shows in this order:")
    public void listsInOrder(List<String> plants) {
        Check.eventually(page, plants.stream().map(data::plantName).toList(), plantsPage::plantNames);
    }

    @Then("the Admin Plants list shows {int} row(s)")
    public void rowCount(int expected) {
        Check.eventually(page, expected, () -> plantsPage.plantNames().size());
    }

    @Then("the Admin Plants list shows {string}")
    public void containsPlant(String plant) {
        String realName = data.plantName(plant);
        Check.eventually(page, true, () -> plantsPage.plantNames().contains(realName));
    }

    @Then("the Admin Plants list does not show {string}")
    public void doesNotContainPlant(String plant) {
        String realName = data.plantName(plant);
        Check.eventually(page, false, () -> plantsPage.plantNames().contains(realName));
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

    @Then("the Admin Plants list shows the empty message {string}")
    public void emptyMessage(String expected) {
        Check.eventually(page, expected, plantsPage::emptyMessage);
    }

    @Then("the Admin Plants filters are cleared")
    public void filtersCleared() {
        Check.eventually(page, "", plantsPage::searchInputValue);
        Check.eventually(page, "", plantsPage::selectedCategoryValue);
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

    @Then("the Edit Plant page shows {string} with a Back to Plants link")
    public void editNotFound(String expected) {
        Check.eventually(page, expected, formPage::notFoundMessage);
        Check.eventually(page, true, formPage::backToPlantsVisible);
    }
}
