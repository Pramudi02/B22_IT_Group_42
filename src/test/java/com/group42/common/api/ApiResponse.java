package com.group42.common.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

/** Status code and JSON body of an API call. */
public class ApiResponse {

    private final int status;
    private final String body;

    public ApiResponse(int status, String body) {
        this.status = status;
        this.body = body;
    }

    public int status() {
        return status;
    }

    public String body() {
        return body;
    }

    /** Value at a path such as "data.totalPrice". A missing or null value gives "null". */
    public String text(String path) {
        JsonElement value = find(path);
        return value.isJsonPrimitive() ? value.getAsString() : value.toString();
    }

    public int number(String path) {
        return find(path).getAsInt();
    }

    /** One field from every item of a list, e.g. texts("data.content", "name"). */
    public List<String> texts(String listPath, String field) {
        List<String> values = new ArrayList<>();
        for (JsonElement item : find(listPath).getAsJsonArray()) {
            JsonElement value = item.getAsJsonObject().get(field);
            values.add(value == null || value.isJsonNull() ? "null" : value.getAsString());
        }
        return values;
    }

    public JsonElement find(String path) {
        JsonElement current = JsonParser.parseString(body);
        for (String key : path.split("\\.")) {
            if (!current.isJsonObject() || !current.getAsJsonObject().has(key)) {
                return JsonNull.INSTANCE;
            }
            current = current.getAsJsonObject().get(key);
        }
        return current;
    }
}
