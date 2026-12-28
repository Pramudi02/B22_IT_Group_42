package com.group42.common.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.pages.LoginPage;
import com.group42.common.support.Check;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;
import java.util.List;
import java.util.Map;

/** Steps that every member can use. */
public class CommonSteps {

    private final TestContext context;
    private final TestData data;

    public CommonSteps(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
    }

    @Given("the API is used without a token")
    public void withoutToken() {
        context.api().useToken(null);
    }

    @Given("the API is used with an admin token")
    public void withAdminToken() {
        useTokenFrom(new AuthApi(context.newApiClient())
                .adminLogin(Config.get("admin.username"), Config.get("admin.password")));
    }

    @Given("the API is used with a client token")
    public void withClientToken() {
        useTokenFrom(new AuthApi(context.newApiClient())
                .clientLogin(Config.get("client.username"), Config.get("client.password")));
    }

    @Given("the admin is logged in to the Admin App")
    public void adminLoggedIn() {
        LoginPage.admin(context.page())
                .loginAs(Config.get("admin.username"), Config.get("admin.password"));
    }

    @Given("the client is logged in to the Client App")
    public void clientLoggedIn() {
        LoginPage.client(context.page())
                .loginAs(Config.get("client.username"), Config.get("client.password"));
    }

    @Given("the client {string} is logged in to the Client App")
    public void clientLoggedIn(String username) {
        data.registerClient(username);
        LoginPage.client(context.page()).loginAs(username, Config.get("client.password"));
    }

    @Given("the main category {string} with the sub-categories:")
    public void categories(String main, List<String> subs) {
        data.createMainCategory(main);
        subs.forEach(sub -> data.createSubCategory(sub, main));
    }

    /** Columns: name, price, stock and, if the category matters, category. */
    @Given("these plants exist:")
    public void plants(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            int stock = Integer.parseInt(row.get("stock"));
            if (row.containsKey("category")) {
                data.createPlant(row.get("name"), row.get("category"), row.get("price"), stock);
            } else {
                data.createPlant(row.get("name"), row.get("price"), stock);
            }
        }
    }

    @When("the health of the app is requested")
    public void health() {
        context.api().get("/api/health");
    }

    @Then("the status code is {int}")
    public void statusCode(int expected) {
        ApiResponse response = context.api().lastResponse();
        assertEquals(expected, response.status(), response.body());
    }

    @Then("the response message is {string}")
    public void responseMessage(String expected) {
        assertEquals(expected, context.api().lastResponse().text("message"));
    }

    @Then("the response field {string} is {string}")
    public void responseField(String path, String expected) {
        assertEquals(expected, context.api().lastResponse().text(path));
    }

    @Then("the stock of {string} is {int}")
    public void stock(String plant, int expected) {
        assertEquals(expected, data.stockOf(plant));
    }

    @Then("the page address is {string}")
    public void pageAddress(String expected) {
        Check.eventually(context.page(), expected, () -> URI.create(context.page().url()).getPath());
    }

    private void useTokenFrom(ApiResponse login) {
        assertEquals(200, login.status(), "Login failed: " + login.body());
        context.api().useToken(login.text("data.token"));
    }
}
