package com.group42.m3sales.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.HashMap;
import java.util.Map;

public class SalesApi {

    private final ApiClient api;

    public SalesApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse sales(Map<String, String> params) {
        return api.get("/api/admin/sales", params);
    }

    public ApiResponse inStockPlants() {
        return api.get("/api/admin/plants/in-stock");
    }

    public ApiResponse sell(Integer plantId, int quantity) {
        Map<String, Object> sale = new HashMap<>();
        sale.put("plantId", plantId);
        sale.put("quantity", quantity);
        return api.post("/api/admin/sales", sale);
    }

    public ApiResponse delete(int saleId) {
        return api.delete("/api/admin/sales/" + saleId);
    }
}
