package com.group42.m5users.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.api.ApiResponse;
import com.group42.common.support.TestContext;
import com.group42.m5users.api.DashboardApi;
import com.group42.m5users.api.UsersApi;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;

public class DashboardApiSteps {

    private final DashboardApi dashboard;
    private final UsersApi users;
    private ApiResponse summary;
    private int allUsers;
    private int activeUsers;
    private int inactiveUsers;

    public DashboardApiSteps(TestContext context) {
        this.dashboard = new DashboardApi(context.api());
        this.users = new UsersApi(context.api());
    }

    @When("the dashboard summary API is called")
    public void callSummary() {
        summary = dashboard.summary();
    }

    @When("the user list totals are requested for the dashboard")
    public void requestTotals() {
        allUsers = totalFor("ALL");
        activeUsers = totalFor("ACTIVE");
        inactiveUsers = totalFor("INACTIVE");
    }

    @Then("the dashboard summary API has the same user counts as the user list")
    public void sameCounts() {
        assertEquals(allUsers, summary.number("data.users.total"), "total");
        assertEquals(activeUsers, summary.number("data.users.active"), "active");
        assertEquals(inactiveUsers, summary.number("data.users.inactive"), "inactive");
    }

    @Then("the dashboard summary API user total is the sum of active and inactive")
    public void totalIsSum() {
        assertEquals(summary.number("data.users.active") + summary.number("data.users.inactive"),
                summary.number("data.users.total"));
    }

    private int totalFor(String status) {
        return users.users(Map.of("status", status)).number("data.totalElements");
    }
}
