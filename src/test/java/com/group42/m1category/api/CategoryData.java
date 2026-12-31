package com.group42.m1category.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Creates categories with their exact names and deletes only those it created.
 * It does not use the shared TestData naming, which shortens names and adds an id.
 */
public class CategoryData {

    private final ApiClient admin;
    private final CategoryApi categories;
    private final List<Integer> createdIds = new ArrayList<>();
    private boolean loggedIn;

    public CategoryData(TestContext context) {
        this.admin = context.newApiClient();
        this.categories = new CategoryApi(admin);
    }

    /** Fails if any existing category name contains the text. Nothing is changed. */
    public void requireNoNameContaining(String text) {
        List<String> names = namesContaining(text);
        if (!names.isEmpty()) {
            throw new IllegalStateException("Precondition not met: these categories already contain \""
                    + text + "\": " + names);
        }
    }

    /** Fails if a category with this name already exists, so no existing record is reused. */
    public void createMainCategory(String name) {
        for (String existing : namesContaining(name)) {
            if (existing.equalsIgnoreCase(name)) {
                throw new IllegalStateException("Precondition not met: category \"" + name
                        + "\" already exists. Remove it first or use a clean database.");
            }
        }
        ApiResponse created = categories.create(Map.of("name", name));
        if (created.status() != 201) {
            throw new IllegalStateException("Category \"" + name + "\" was not created: " + created.body());
        }
        createdIds.add(created.number("data.id"));
    }

    /** Deletes the categories of this scenario, newest first. Other records are never touched. */
    public void cleanUp() {
        List<String> failures = new ArrayList<>();
        for (int i = createdIds.size() - 1; i >= 0; i--) {
            int id = createdIds.get(i);
            ApiResponse deleted = categories().delete(id);
            if (deleted.status() != 200 && deleted.status() != 404) {
                failures.add("id " + id + ": " + deleted.status() + " " + deleted.body());
            }
        }
        createdIds.clear();
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Test categories were not deleted: " + failures);
        }
    }

    private List<String> namesContaining(String text) {
        ApiResponse found = categories().list(Map.of("search", text, "size", "100"));
        if (found.status() != 200) {
            throw new IllegalStateException("Category search failed: " + found.body());
        }
        return found.texts("data.content", "name");
    }

    private CategoryApi categories() {
        if (!loggedIn) {
            ApiResponse login = new AuthApi(admin)
                    .adminLogin(Config.get("admin.username"), Config.get("admin.password"));
            if (login.status() != 200) {
                throw new IllegalStateException("Admin login failed: " + login.body());
            }
            admin.useToken(login.text("data.token"));
            loggedIn = true;
        }
        return categories;
    }
}
