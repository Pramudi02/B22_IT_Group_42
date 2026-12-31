package com.group42.m1category.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import java.util.Map;

public class CategoryApi {

    private static final String CATEGORIES = "/api/admin/categories";

    private final ApiClient api;

    public CategoryApi(ApiClient api) {
        this.api = api;
    }

    /** Params: search, parentId, page, size, sortBy, sortDir. */
    public ApiResponse list(Map<String, String> params) {
        return api.get(CATEGORIES, params);
    }

    public ApiResponse get(int categoryId) {
        return api.get(CATEGORIES + "/" + categoryId);
    }

    /** The body is a plain map, so a test can send a missing or invalid name or parentId. */
    public ApiResponse create(Map<String, Object> body) {
        return api.post(CATEGORIES, body);
    }

    public ApiResponse update(int categoryId, Map<String, Object> body) {
        return api.put(CATEGORIES + "/" + categoryId, body);
    }

    public ApiResponse delete(int categoryId) {
        return api.delete(CATEGORIES + "/" + categoryId);
    }

    public ApiResponse mainCategories() {
        return api.get(CATEGORIES + "/main");
    }

    /** Leaves out the category that is being edited. */
    public ApiResponse mainCategoriesExcluding(int categoryId) {
        return api.get(CATEGORIES + "/main", Map.of("excludeId", String.valueOf(categoryId)));
    }

    public ApiResponse subCategories() {
        return api.get(CATEGORIES + "/sub");
    }
}
