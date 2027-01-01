package com.group42.m5users.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;

public class DashboardApi {

    private final ApiClient api;

    public DashboardApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse summary() {
        return api.get("/api/admin/dashboard/summary");
    }
}
