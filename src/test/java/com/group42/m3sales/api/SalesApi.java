package com.group42.m3sales.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

public class SalesApi {

    private final ApiClient api;

    public SalesApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse sales(Map<String, String> params) {
        return api.get("/api/admin/sales", params);
    }
}
