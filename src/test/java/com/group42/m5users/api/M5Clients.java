package com.group42.m5users.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import java.util.HashMap;
import java.util.Map;

/** Clients of one scenario. Users cannot be deleted, so every run registers new ones. */
public class M5Clients {

    private final TestContext context;
    private final TestData data;
    private final Map<String, Integer> ids = new HashMap<>();
    private UsersApi users;

    public M5Clients(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
    }

    /** Puts the scenario id after "m5": "m5_client08" becomes "m5a1b2c_client08". Also for emails. */
    public String realName(String name) {
        return name.replaceFirst("^m5", data.plantName("m5"));
    }

    /** Registers like the Register page, because a plain API client cannot log in (G42-M4-BUG-02). */
    public void register(String username, String fullName, String email) {
        String password = Config.get("client.password");
        ApiResponse response = context.newApiClient().postLikePage("/api/client/public/auth/register",
                Map.of("fullName", fullName, "email", realName(email), "username", realName(username),
                        "password", password, "confirmPassword", password));
        ids.put(username, expect(201, response).number("data.id"));
    }

    public int idOf(String username) {
        if (!ids.containsKey(username)) {
            throw new IllegalArgumentException("\"" + username + "\" was not registered in this scenario");
        }
        return ids.get(username);
    }

    public void activate(String username) {
        expect(200, users().activate(idOf(username)));
    }

    public void deactivate(String username) {
        expect(200, users().deactivate(idOf(username)));
    }

    public String statusOf(String username) {
        return expect(200, users().users(Map.of("search", realName(username))))
                .texts("data.content", "status").get(0);
    }

    public int adminId() {
        return adminLogin().number("data.user.id");
    }

    public ApiClient adminClient() {
        return clientWith(adminLogin().text("data.token"));
    }

    public ApiClient clientOf(String username) {
        return clientWith(tokenOf(username));
    }

    public String tokenOf(String username) {
        return expect(200, new AuthApi(context.newApiClient())
                .clientLogin(realName(username), Config.get("client.password"))).text("data.token");
    }

    /** Uses the token of the scenario. */
    public ApiResponse purchases() {
        return context.api().get("/api/client/purchases");
    }

    private ApiClient clientWith(String token) {
        ApiClient client = context.newApiClient();
        client.useToken(token);
        return client;
    }

    private UsersApi users() {
        if (users == null) {
            users = new UsersApi(adminClient());
        }
        return users;
    }

    private ApiResponse adminLogin() {
        return expect(200, new AuthApi(context.newApiClient())
                .adminLogin(Config.get("admin.username"), Config.get("admin.password")));
    }

    private ApiResponse expect(int status, ApiResponse response) {
        if (response.status() != status) {
            throw new IllegalStateException("Test client was not prepared: " + response.body());
        }
        return response;
    }
}
