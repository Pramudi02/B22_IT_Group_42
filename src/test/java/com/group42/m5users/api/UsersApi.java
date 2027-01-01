package com.group42.m5users.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

public class UsersApi {

    private final ApiClient api;

    public UsersApi(ApiClient api) {
        this.api = api;
    }

    /** Parameters: search, status, page, size, sortBy, sortDir. */
    public ApiResponse users(Map<String, String> params) {
        return api.get("/api/admin/users", params);
    }

    public ApiResponse activate(int userId) {
        return api.patch("/api/admin/users/" + userId + "/activate");
    }

    public ApiResponse deactivate(int userId) {
        return api.patch("/api/admin/users/" + userId + "/deactivate");
    }
}
