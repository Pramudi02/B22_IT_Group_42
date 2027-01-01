package com.group42.m4client.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

public class RegistrationApi {

    private final ApiClient api;

    public RegistrationApi(ApiClient api) {
        this.api = api;
    }

    public ApiResponse register(Map<String, String> fields) {
        return api.post("/api/client/public/auth/register", fields);
    }
}
