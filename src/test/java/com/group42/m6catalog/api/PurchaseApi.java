package com.group42.m6catalog.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.math.BigDecimal;
import java.util.Map;

public class PurchaseApi {

    private final ApiClient api;

    public PurchaseApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse buyInfo(int plantId) {
        return api.get("/api/client/plants/" + plantId + "/buy-info");
    }

    /** BigDecimal, because one test sends a quantity of 2.5. */
    public ApiResponse buy(int plantId, BigDecimal quantity) {
        return api.post("/api/client/purchases", Map.of("plantId", plantId, "quantity", quantity));
    }
}
