package com.group42.common.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import java.util.Map;

/** Sends requests with Playwright. The token is added here, so no other class handles headers. */
public class ApiClient {

    private final APIRequestContext request;
    private String token;
    private ApiResponse lastResponse;

    public ApiClient(APIRequestContext request) {
        this.request = request;
    }

    /** Token for the next requests. Use null to send requests without a token. */
    public void useToken(String token) {
        this.token = token;
    }

    public ApiResponse lastResponse() {
        return lastResponse;
    }

    public ApiResponse get(String path) {
        return get(path, Map.of());
    }

    public ApiResponse get(String path, Map<String, String> params) {
        RequestOptions options = RequestOptions.create();
        params.forEach(options::setQueryParam);
        return send("GET", path, options);
    }

    public ApiResponse post(String path, Object body) {
        return send("POST", path, RequestOptions.create().setData(body));
    }

    /** Sends the request like the web pages do. They add this header, a plain API call does not. */
    public ApiResponse postLikePage(String path, Object body) {
        return send("POST", path, RequestOptions.create().setData(body)
                .setHeader("X-Requested-With", "XMLHttpRequest"));
    }

    public ApiResponse put(String path, Object body) {
        return send("PUT", path, RequestOptions.create().setData(body));
    }

    public ApiResponse patch(String path) {
        return send("PATCH", path, RequestOptions.create());
    }

    public ApiResponse delete(String path) {
        return send("DELETE", path, RequestOptions.create());
    }

    private ApiResponse send(String method, String path, RequestOptions options) {
        options.setMethod(method);
        if (token != null) {
            options.setHeader("Authorization", "Bearer " + token);
        }
        APIResponse response = request.fetch(path, options);
        lastResponse = new ApiResponse(response.status(), response.text());
        return lastResponse;
    }
}
