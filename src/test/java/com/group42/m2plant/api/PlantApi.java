package com.group42.m2plant.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

/** Wrapper for the Admin Plant Management REST endpoints (and sale setup for delete checks). */
public class PlantApi {

    private static final String PLANTS = "/api/admin/plants";

    private final ApiClient api;

    public PlantApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse list() {
        return api.get(PLANTS);
    }

    public ApiResponse list(Map<String, String> params) {
        return api.get(PLANTS, params);
    }

    public ApiResponse get(int id) {
        return api.get(PLANTS + "/" + id);
    }

    public ApiResponse create(Map<String, Object> body) {
        return api.post(PLANTS, body);
    }

    public ApiResponse update(int id, Map<String, Object> body) {
        return api.put(PLANTS + "/" + id, body);
    }

    public ApiResponse delete(int id) {
        return api.delete(PLANTS + "/" + id);
    }

    public ApiResponse inStock() {
        return api.get(PLANTS + "/in-stock");
    }

    public ApiResponse recordSale(int plantId, int quantity) {
        return api.post("/api/admin/sales", Map.of("plantId", plantId, "quantity", quantity));
    }
}
