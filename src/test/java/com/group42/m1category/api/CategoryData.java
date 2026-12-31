package com.group42.m1category.api;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import com.group42.common.support.Config;
import com.group42.common.support.TestContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
    private final Map<String, Integer> idsByName = new LinkedHashMap<>();
    private final List<String> browserCreatedNames = new ArrayList<>();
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
        requireNotExists(name);
        create(name, null);
    }

    public void createSubCategory(String name, String parentName) {
        requireNotExists(name);
        create(name, categoryId(parentName));
    }

    public int categoryId(String name) {
        if (!idsByName.containsKey(name)) {
            throw new IllegalArgumentException("Category \"" + name + "\" was not created in this scenario");
        }
        return idsByName.get(name);
    }

    /** Records an ID created by a request under test so cleanup still deletes it if assertions fail. */
    public void trackCreated(ApiResponse response) {
        if (response.status() == 201) {
            int id = response.number("data.id");
            createdIds.add(id);
            idsByName.put(response.text("data.name"), id);
        }
    }

    /** Fails if a category with this exact name (case-insensitive) already exists. */
    public void requireNotExists(String name) {
        for (String existing : namesContaining(name)) {
            if (existing.equalsIgnoreCase(name)) {
                throw new IllegalStateException("Precondition not met: category \"" + name
                        + "\" already exists. Remove it first or use a clean database.");
            }
        }
    }

    public boolean existsById(String name) {
        return categories().get(categoryId(name)).status() == 200;
    }

    public List<String> mainCategoryNames() {
        ApiResponse response = categories().mainCategories();
        if (response.status() != 200) {
            throw new IllegalStateException("Main categories request failed: " + response.body());
        }
        return response.texts("data", "name");
    }

    /** Records a name that did not exist before a browser action so cleanup removes it if created. */
    public void trackIfCreatedByBrowser(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        for (String existing : namesContaining(name)) {
            if (existing.equalsIgnoreCase(name)) {
                return;
            }
        }
        browserCreatedNames.add(name);
    }

    /** Deletes the categories of this scenario, newest first. Other records are never touched. */
    public void cleanUp() {
        resolveBrowserCreatedIds();
        List<String> failures = new ArrayList<>();
        for (int i = createdIds.size() - 1; i >= 0; i--) {
            int id = createdIds.get(i);
            ApiResponse deleted = categories().delete(id);
            if (deleted.status() != 200 && deleted.status() != 404) {
                failures.add("id " + id + ": " + deleted.status() + " " + deleted.body());
            }
        }
        createdIds.clear();
        idsByName.clear();
        browserCreatedNames.clear();
        if (!failures.isEmpty()) {
            throw new IllegalStateException("Test categories were not deleted: " + failures);
        }
    }

    private void resolveBrowserCreatedIds() {
        for (String name : browserCreatedNames) {
            ApiResponse found = categories().list(Map.of("search", name, "size", "100"));
            if (found.status() != 200) {
                continue;
            }
            List<String> names = found.texts("data.content", "name");
            List<String> ids = found.texts("data.content", "id");
            for (int i = 0; i < names.size(); i++) {
                if (names.get(i).equalsIgnoreCase(name)) {
                    int id = Integer.parseInt(ids.get(i));
                    if (!createdIds.contains(id)) {
                        createdIds.add(id);
                    }
                }
            }
        }
    }

    private void create(String name, Integer parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        if (parentId != null) {
            body.put("parentId", parentId);
        }
        ApiResponse created = categories().create(body);
        if (created.status() != 201) {
            throw new IllegalStateException("Category \"" + name + "\" was not created: " + created.body());
        }
        int id = created.number("data.id");
        createdIds.add(id);
        idsByName.put(name, id);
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
