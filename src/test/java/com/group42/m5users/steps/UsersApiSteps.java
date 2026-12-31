package com.group42.m5users.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.api.ApiResponse;
import com.group42.common.support.TestContext;
import com.group42.m5users.api.M5Clients;
import com.group42.m5users.api.UsersApi;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class UsersApiSteps {

    private final TestContext context;
    private final M5Clients clients;
    private final UsersApi users;
    private ApiResponse response;

    public UsersApiSteps(TestContext context, M5Clients clients) {
        this.context = context;
        this.clients = clients;
        this.users = new UsersApi(context.api());
    }

    /** Registered in the order of the table. */
    @Given("the M5 clients are registered:")
    public void register(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            clients.register(row.get("username"), row.get("full name"), row.get("email"));
        }
    }

    @Given("the M5 client {string} is deactivated")
    public void deactivate(String username) {
        clients.deactivate(username);
    }

    @Given("the M5 client {string} is activated again")
    public void activate(String username) {
        clients.activate(username);
    }

    @Given("the M5 client {string} is logged in to the API")
    public void useClientToken(String username) {
        context.api().useToken(clients.tokenOf(username));
    }

    @When("the user list API is called without parameters")
    public void callUsers() {
        response = users.users(Map.of());
    }

    @When("the user list API is called with:")
    public void callUsersWith(Map<String, String> params) {
        response = users.users(params);
    }

    @When("the user list API is searched for {string} in capital letters")
    public void searchInCapitals(String text) {
        response = users.users(Map.of("search", clients.realName(text).toUpperCase()));
    }

    @When("the user API deactivates the M5 client {string}")
    public void callDeactivate(String username) {
        response = users.deactivate(clients.idOf(username));
    }

    @When("the user API activates the M5 client {string}")
    public void callActivate(String username) {
        response = users.activate(clients.idOf(username));
    }

    @When("the user API deactivates the default admin")
    public void callDeactivateAdmin() {
        response = users.deactivate(clients.adminId());
    }

    @When("the M5 client purchases are requested with the old token")
    public void callPurchases() {
        response = clients.purchases();
    }

    @Then("the user API returns the M5 client {string} with the status {string}")
    public void returnedClient(String username, String status) {
        assertEquals(clients.realName(username), response.text("data.username"));
        assertEquals(status, response.text("data.status"));
    }

    @Then("the M5 client {string} still has the status {string}")
    public void stillHasStatus(String username, String expected) {
        assertEquals(expected, clients.statusOf(username));
    }

    @Then("the user list API returns only users with the {word} {string}")
    public void onlyUsersWith(String field, String expected) {
        assertEquals(Set.of(expected), Set.copyOf(response.texts("data.content", field)));
    }

    @Then("the user list API returns {string}")
    public void returned(String username) {
        assertTrue(usernames().contains(clients.realName(username)), username + " is missing: " + usernames());
    }

    @Then("the user list API does not return {string}")
    public void notReturned(String username) {
        assertFalse(usernames().contains(clients.realName(username)), username + " is in the list");
    }

    @Then("the user list API returns only:")
    public void returnsOnly(List<String> expected) {
        assertEquals(expected.stream().map(clients::realName).sorted().toList(),
                usernames().stream().sorted().toList());
    }

    @Then("the user list API starts with:")
    public void startsWith(List<String> expected) {
        assertEquals(expected.stream().map(clients::realName).toList(),
                usernames().stream().limit(expected.size()).toList());
    }

    private List<String> usernames() {
        return response.texts("data.content", "username");
    }
}
