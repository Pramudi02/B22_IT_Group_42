package com.group42.m3sales.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Prepares the sales and purchases a scenario needs. TestData deletes them afterwards. */
public class SalesData {

    private final TestContext context;
    private final TestData data;
    private final Map<String, Integer> saleIds = new HashMap<>();
    private final Map<String, Instant> soldDates = new HashMap<>();

    public SalesData(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
    }

    public void sellAsAdmin(String plant, int quantity) {
        ApiResponse sale = new SalesApi(admin()).sell(data.plantId(plant), quantity);
        remember(plant, sale);
        soldDates.put(plant, Instant.parse(sale.text("data.soldDate")));
    }

    public void buyAsClient(String username, String plant, int quantity) {
        data.registerClient(username);
        ApiClient client = context.newApiClient();
        login(client, new AuthApi(client).clientLogin(username, Config.get("client.password")));
        remember(plant, client.post("/api/client/purchases",
                Map.of("plantId", data.plantId(plant), "quantity", quantity)));
    }

    /** ID of the last sale or purchase of the plant. */
    public int saleId(String plant) {
        return saleIds.get(plant);
    }

    /** Time of the last admin sale of the plant. */
    public Instant soldDate(String plant) {
        return soldDates.get(plant);
    }

    /** Number of all sales in the app. */
    public int totalSales() {
        return new SalesApi(admin()).sales(Map.of()).number("data.totalElements");
    }

    private ApiClient admin() {
        ApiClient admin = context.newApiClient();
        login(admin, new AuthApi(admin).adminLogin(Config.get("admin.username"), Config.get("admin.password")));
        return admin;
    }

    private void login(ApiClient api, ApiResponse login) {
        if (login.status() != 200) {
            throw new IllegalStateException("Login failed: " + login.body());
        }
        api.useToken(login.text("data.token"));
    }

    private void remember(String plant, ApiResponse created) {
        if (created.status() != 201) {
            throw new IllegalStateException("Sale was not created: " + created.body());
        }
        saleIds.put(plant, created.number("data.id"));
    }
}
