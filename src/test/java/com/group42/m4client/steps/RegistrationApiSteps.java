package com.group42.m4client.steps;

import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.m4client.api.RegistrationApi;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RegistrationApiSteps {

    private final String id = UUID.randomUUID().toString().substring(0, 5);
    private final AuthApi auth;
    private final RegistrationApi registration;

    public RegistrationApiSteps(TestContext context) {
        this.auth = new AuthApi(context.api());
        this.registration = new RegistrationApi(context.api());
    }

    @Given("an account {string} is registered through the API")
    public void existingAccount(String username) {
        var response = registration.register(account(username + id, email(username)));
        if (response.status() != 201) {
            throw new IllegalStateException("Account was not registered: " + response.body());
        }
    }

    @When("registration is sent with:")
    public void register(Map<String, String> fields) {
        Map<String, String> body = new HashMap<>();
        fields.forEach((key, value) -> body.put(key, unique(value)));
        registration.register(body);
    }

    @When("registration is sent with an empty body")
    public void registerEmpty() {
        registration.register(Map.of());
    }

    @When("registration is sent for username {string} and email {string}")
    public void registerAs(String username, String email) {
        registration.register(account(unique(username), unique(email)));
    }

    @When("registration is sent for username {string} with an email of {int} characters at {string}")
    public void registerLongEmail(String username, int length, String domain) {
        String end = "@" + domain;
        String start = id + "a".repeat(length - end.length() - id.length());
        registration.register(account(username + id, start + end));
    }

    @When("the account {string} logs in through the API")
    public void logIn(String username) {
        auth.clientLogin(username + id, Config.get("client.password"));
    }

    private Map<String, String> account(String username, String email) {
        return new HashMap<>(Map.of("fullName", "M4 Api User", "email", email, "username", username,
                "password", Config.get("client.password"),
                "confirmPassword", Config.get("client.password")));
    }

    private String email(String username) {
        return username + id + "@test.com";
    }

    private String unique(String value) {
        return value.replace("{id}", id).replace("{ID}", id.toUpperCase());
    }
}
