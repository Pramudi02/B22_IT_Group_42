package com.group42.m4client.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

public class ClientApi {

    private final ApiClient api;

    public ClientApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse purchases(Map<String, String> params) {
        return api.get("/api/client/purchases", params);
    }

    public ApiResponse buy(int plantId, int quantity) {
        return api.post("/api/client/purchases", Map.of("plantId", plantId, "quantity", quantity));
    }

    public ApiResponse plant(int plantId) {
        return api.get("/api/client/public/plants/" + plantId);
    }
}
