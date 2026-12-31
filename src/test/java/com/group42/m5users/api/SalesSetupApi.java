package com.group42.m5users.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

/** Prepares sales for the dashboard tests. */
public class SalesSetupApi {

    private final ApiClient api;

    public SalesSetupApi(ApiClient api) {
        this.api = api;
    }

    /** Needs an admin token. */
    public ApiResponse sell(int plantId, int quantity) {
        return api.post("/api/admin/sales", Map.of("plantId", plantId, "quantity", quantity));
    }

    /** Needs a client token. */
    public ApiResponse buy(int plantId, int quantity) {
        return api.post("/api/client/purchases", Map.of("plantId", plantId, "quantity", quantity));
    }
}
