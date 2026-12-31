package com.group42.m5users.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.support.TestContext;
import com.group42.m5users.pages.DashboardPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;

public class DashboardUiSteps {

    private final DashboardPage dashboard;
    private Map<String, Integer> countsBefore;

    public DashboardUiSteps(TestContext context) {
        this.dashboard = new DashboardPage(context.page());
    }

    @Given("the dashboard is opened and its values are kept")
    public void keepValues() {
        dashboard.open();
        countsBefore = counts();
    }

    @When("the dashboard is opened again")
    public void open() {
        dashboard.open();
    }

    @Then("the dashboard counts changed by:")
    public void countsChangedBy(Map<String, Integer> changes) {
        Map<String, Integer> countsNow = counts();
        changes.forEach((name, change) ->
                assertEquals(countsBefore.get(name) + change, countsNow.get(name), name));
    }

    private Map<String, Integer> counts() {
        return Map.of(
                "Main categories", dashboard.mainCategories(),
                "Sub-categories", dashboard.subCategories(),
                "Total plants", dashboard.totalPlants(),
                "Low stock", dashboard.lowStock(),
                "Total sales", dashboard.totalSales(),
                "Total users", dashboard.totalUsers(),
                "Active users", dashboard.activeUsers(),
                "Inactive users", dashboard.inactiveUsers());
    }
}
