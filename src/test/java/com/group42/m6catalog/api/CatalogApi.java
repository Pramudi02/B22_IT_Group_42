package com.group42.m6catalog.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

public class CatalogApi {

    private final ApiClient api;

    public CatalogApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse plants(Map<String, String> params) {
        return api.get("/api/client/public/plants", params);
    }

    public ApiResponse categories() {
        return api.get("/api/client/public/categories");
    }
}
