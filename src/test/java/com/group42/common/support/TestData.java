package com.group42.common.support;

import com.group42.common.api.ApiClient;
import com.group42.common.api.ApiResponse;
import com.group42.common.api.AuthApi;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Creates the data a scenario needs through the API and removes it afterwards.
 * Feature files use plain names ("m6 Fern"). The real name also has an id ("m6a1b2c Fern"),
 * so scenarios never meet each other's data.
 */
public class TestData {

    private static final String CATEGORIES = "/api/admin/categories";
    private static final String PLANTS = "/api/admin/plants";
    private static final String SALES = "/api/admin/sales";

    private final String id = UUID.randomUUID().toString().substring(0, 5);
    private final ApiClient admin;
    private final Map<String, Integer> categoryIds = new LinkedHashMap<>();
    private final Map<String, Integer> plantIds = new LinkedHashMap<>();
    private boolean loggedIn;
    private boolean idUsed;

    public TestData(TestContext context) {
        this.admin = context.newApiClient();
    }

    /** Puts the scenario id after the first word: "m6 Rose Bush" becomes "m6a1b2c Rose Bush". */
    public String plantName(String name) {
        idUsed = true;
        return name.replaceFirst("^(\\w+)", "$1" + id);
    }

    /** Category names have a limit of 10 characters: "m6Garden" becomes "m6Gara1b2c". */
    public String categoryName(String name) {
        idUsed = true;
        return name.substring(0, Math.min(5, name.length())) + id;
    }

    public int plantId(String name) {
        return known(plantIds, name);
    }

    public int categoryId(String name) {
        return known(categoryIds, name);
    }

    public void createMainCategory(String name) {
        createCategory(name, null);
    }

    public void createSubCategory(String name, String mainName) {
        createCategory(name, categoryId(mainName));
    }

    public void createPlant(String name, String subCategory, String price, int stock) {
        Map<String, Object> plant = Map.of("name", plantName(name), "categoryId", categoryId(subCategory),
                "price", Double.parseDouble(price), "quantity", stock);
        plantIds.put(name, idOf(admin().post(PLANTS, plant)));
    }

    /** Creates a plant in a sub-category made for this scenario. */
    public void createPlant(String name, String price, int stock) {
        String main = name.substring(0, 2) + "Main";
        String sub = name.substring(0, 2) + "Sub";
        if (!categoryIds.containsKey(sub)) {
            createMainCategory(main);
            createSubCategory(sub, main);
        }
        createPlant(name, sub, price, stock);
    }

    public int stockOf(String plantName) {
        return admin().get(PLANTS + "/" + plantId(plantName)).number("data.quantity");
    }

    /**
     * Registers a Client the first time it is used. Users cannot be deleted, so it is then reused.
     * It is registered like on the Register page, because a plain API client cannot log in (G42-M4-BUG-02).
     */
    public void registerClient(String username) {
        Map<String, Object> client = new HashMap<>();
        client.put("fullName", "Test Client");
        client.put("email", username + "@example.com");
        client.put("username", username);
        client.put("password", Config.get("client.password"));
        client.put("confirmPassword", Config.get("client.password"));
        ApiResponse response = admin().postLikePage("/api/client/public/auth/register", client);
        boolean alreadyThere = response.text("errors.username").contains("already");
        if (response.status() != 201 && !alreadyThere) {
            throw new IllegalStateException("Could not register " + username + ": " + response.body());
        }
    }

    /** Deletes everything that has the id of this scenario, also what the test itself created. */
    public void cleanUp() {
        if (idUsed) {
            deleteAll(SALES);
            deleteAll(PLANTS);
            deleteAll(CATEGORIES);
        }
    }

    /** Newest first, so sub-categories go before their main category. */
    private void deleteAll(String path) {
        admin().get(path, Map.of("search", id, "size", "100")).texts("data.content", "id").stream()
                .map(Integer::valueOf).sorted(Comparator.reverseOrder())
                .forEach(itemId -> admin.delete(path + "/" + itemId));
    }

    private void createCategory(String name, Integer parentId) {
        Map<String, Object> category = new HashMap<>();
        category.put("name", categoryName(name));
        if (parentId != null) {
            category.put("parentId", parentId);
        }
        categoryIds.put(name, idOf(admin().post(CATEGORIES, category)));
    }

    private ApiClient admin() {
        if (!loggedIn) {
            ApiResponse login = new AuthApi(admin)
                    .adminLogin(Config.get("admin.username"), Config.get("admin.password"));
            if (login.status() != 200) {
                throw new IllegalStateException("Admin login failed: " + login.body());
            }
            admin.useToken(login.text("data.token"));
            loggedIn = true;
        }
        return admin;
    }

    private int idOf(ApiResponse created) {
        if (created.status() != 201) {
            throw new IllegalStateException("Test data was not created: " + created.body());
        }
        return created.number("data.id");
    }

    private int known(Map<String, Integer> ids, String name) {
        if (!ids.containsKey(name)) {
            throw new IllegalArgumentException("\"" + name + "\" was not created in this scenario");
        }
        return ids.get(name);
    }
}
