package com.group42.common.api;

import java.util.Map;

public class AuthApi {

    private final ApiClient api;

    public AuthApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse adminLogin(String username, String password) {
        return api.post("/api/admin/auth/login", Map.of("username", username, "password", password));
    }

    public ApiResponse clientLogin(String username, String password) {
        return api.post("/api/client/public/auth/login", Map.of("username", username, "password", password));
    }
}
