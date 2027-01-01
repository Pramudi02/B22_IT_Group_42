package com.group42.m5users.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m5users.api.M5Clients;
import com.group42.m5users.api.SalesSetupApi;
import com.group42.m5users.pages.AdminListsPage;
import com.group42.m5users.pages.DashboardPage;
import com.group42.m5users.pages.SalesListPage;
import com.group42.m5users.pages.UsersPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class DashboardUiSteps {

    private final TestData data;
    private final M5Clients clients;
    private final Page page;
    private final DashboardPage dashboard;
    private final SalesListPage sales;
    private final UsersPage users;
    private final AdminListsPage lists;
    private Map<String, Integer> countsBefore;
    private Map<String, Integer> countsNow;
    private BigDecimal revenueBefore;
    private BigDecimal revenueNow;

    public DashboardUiSteps(TestContext context, TestData data, M5Clients clients) {
        this.data = data;
        this.clients = clients;
        this.page = context.page();
        this.dashboard = new DashboardPage(page);
        this.sales = new SalesListPage(page);
        this.users = new UsersPage(page);
        this.lists = new AdminListsPage(page);
    }

    @Given("the dashboard is open")
    public void open() {
        dashboard.open();
    }

    @Given("the dashboard is opened and its values are kept")
    public void keepValues() {
        dashboard.open();
        countsBefore = counts();
        revenueBefore = dashboard.totalRevenue();
    }

    @Given("the M5 admin sells {int} of {string}")
    public void sell(int quantity, String plant) {
        assertEquals(201, new SalesSetupApi(clients.adminClient()).sell(data.plantId(plant), quantity).status());
    }

    @Given("the M5 client {string} buys {int} of {string}")
    public void buy(String username, int quantity, String plant) {
        assertEquals(201, new SalesSetupApi(clients.clientOf(username)).buy(data.plantId(plant), quantity).status());
    }

    @When("the dashboard is opened again")
    public void openAgain() {
        dashboard.open();
        countsNow = counts();
        revenueNow = dashboard.totalRevenue();
    }

    @When("the dashboard check opens the Sales list with the customer type {string}")
    public void openSales(String customerType) {
        sales.open();
        sales.chooseCustomerType(customerType);
    }

    @When("the dashboard check opens the Categories list")
    public void openCategories() {
        lists.openCategories();
    }

    @When("the dashboard check opens the Plants list")
    public void openPlants() {
        lists.openPlants();
    }

    @When("the dashboard link View users is clicked")
    public void clickViewUsers() {
        dashboard.clickViewUsers();
    }

    @Then("the dashboard counts changed by:")
    public void countsChangedBy(Map<String, Integer> changes) {
        changes.forEach((name, change) ->
                assertEquals(countsBefore.get(name) + change, countsNow.get(name), name));
    }

    /** Also checks the two decimal places, because BigDecimal compares them too. */
    @Then("the dashboard total revenue changed by {string}")
    public void revenueChangedBy(String change) {
        assertEquals(revenueBefore.add(new BigDecimal(change)), revenueNow);
    }

    @Then("the dashboard count {string} equals the total in the Sales list summary")
    public void equalsSalesTotal(String name) {
        Check.eventually(page, countsNow.get(name), () -> totalIn(sales.summary()));
    }

    @Then("the dashboard count {string} equals the total in the user list summary")
    public void equalsUserTotal(String name) {
        Check.eventually(page, countsNow.get(name), () -> totalIn(users.summary()));
    }

    @Then("the dashboard category counts match the Categories list")
    public void matchCategoriesList() {
        List<String> parents = lists.categoryParents();
        int mainCategories = Collections.frequency(parents, "—");
        assertEquals(mainCategories, countsNow.get("Main categories"), "Main categories");
        assertEquals(parents.size() - mainCategories, countsNow.get("Sub-categories"), "Sub-categories");
    }

    @Then("the dashboard low stock count matches the Low badges in the Plants list")
    public void matchLowBadges() {
        assertEquals(countsNow.get("Low stock"), lists.lowBadges().size(), "Low badges");
    }

    /** "Showing 1–10 of 23 sales" gives 23, and an empty summary gives 0. */
    private int totalIn(String summary) {
        return summary.isEmpty() ? 0
                : Integer.parseInt(summary.replaceAll(".* of ([\\d,]+) .*", "$1").replace(",", ""));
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
