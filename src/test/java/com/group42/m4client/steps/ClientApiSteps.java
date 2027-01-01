package com.group42.m4client.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m4client.api.ClientApi;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;

public class ClientApiSteps {

    private final TestContext context;
    private final TestData data;
    private final ClientApi client;

    public ClientApiSteps(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
        this.client = new ClientApi(context.api());
    }

    @Given("the API is used with the token {string}")
    public void withToken(String token) {
        context.api().useToken(token);
    }

    @Given("the API is used as the registered client {string}")
    public void asClient(String username) {
        data.registerClient(username);
        ApiResponse login = new AuthApi(context.newApiClient())
                .clientLogin(username, Config.get("client.password"));
        assertEquals(200, login.status(), login.body());
        context.api().useToken(login.text("data.token"));
    }

    @Given("{string} has bought {int} of {string}")
    public void hasBought(String username, int quantity, String plant) {
        asClient(username);
        ApiResponse purchase = client.buy(data.plantId(plant), quantity);
        assertEquals(201, purchase.status(), purchase.body());
    }

    @When("the purchases are requested through the API")
    public void purchases() {
        client.purchases(Map.of());
    }

    @When("the purchases are requested with sort direction {string}")
    public void purchasesSorted(String direction) {
        client.purchases(Map.of("sortDir", direction));
    }

    @When("the plant with id {int} is requested through the API")
    public void plant(int id) {
        client.plant(id);
    }

    @Then("the purchases contain only {string}")
    public void onlyPlant(String plant) {
        assertEquals(List.of(data.plantName(plant)),
                context.api().lastResponse().texts("data.content", "plantName"));
    }
}
