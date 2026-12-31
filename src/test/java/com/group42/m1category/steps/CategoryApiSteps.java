package com.group42.m1category.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.TestContext;
import com.group42.m1category.api.CategoryApi;
import com.group42.m1category.api.CategoryData;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CategoryApiSteps {

    private final TestContext context;
    private final CategoryData data;
    private final CategoryApi categories;

    public CategoryApiSteps(TestContext context, CategoryData data) {
        this.context = context;
        this.data = data;
        this.categories = new CategoryApi(context.api());
    }

    @Given("the M1 category data has no name containing {string}")
    public void noCategoryContains(String text) {
        data.requireNoNameContaining(text);
    }

    @Given("the M1 main categories exist:")
    public void mainCategoriesExist(List<String> names) {
        names.forEach(data::createMainCategory);
    }

    @Given("the M1 main category {string} exists")
    public void mainCategoryExists(String name) {
        data.createMainCategory(name);
    }

    @Given("the M1 main category {string} exists with sub-category {string}")
    public void mainCategoryWithSubExists(String mainName, String subName) {
        data.createMainCategory(mainName);
        data.createSubCategory(subName, mainName);
    }

    @Given("the M1 category {string} does not exist")
    public void categoryDoesNotExist(String name) {
        data.requireNotExists(name);
    }

    @When("the category list is searched for {string}")
    public void searchCategoryList(String text) {
        categories.list(Map.of("search", text));
    }

    @When("the M1 category list is requested")
    public void requestCategoryList() {
        categories.list(Map.of());
    }

    @When("the M1 main category list is requested")
    public void requestMainCategories() {
        categories.mainCategories();
    }

    @When("the M1 sub-category list is requested")
    public void requestSubCategories() {
        categories.subCategories();
    }

    @When("the M1 category {string} is requested by ID")
    public void requestCategoryById(String name) {
        categories.get(data.categoryId(name));
    }

    @When("the M1 category {string} is created with a null parent ID")
    public void createCategoryWithNullParent(String name) {
        data.trackCreated(categories.create(categoryBody(name, null)));
    }

    @When("the M1 category {string} is created under parent {string}")
    public void createCategoryUnderParent(String name, String parentName) {
        data.trackCreated(categories.create(categoryBody(name, data.categoryId(parentName))));
    }

    @When("the M1 category {string} is updated to {string} with a null parent ID")
    public void updateCategoryWithNullParent(String existingName, String newName) {
        categories.update(data.categoryId(existingName), categoryBody(newName, null));
    }

    @When("the M1 category {string} is deleted by ID")
    public void deleteCategoryById(String name) {
        categories.delete(data.categoryId(name));
    }

    @Then("the category list contains only {string}")
    public void listContainsOnly(String name) {
        assertEquals(List.of(name), context.api().lastResponse().texts("data.content", "name"));
    }

    @Then("the M1 category response data includes {string}")
    public void responseDataIncludes(String name) {
        assertTrue(context.api().lastResponse().texts("data", "name").contains(name));
    }

    @Then("every category in the M1 response data has no parent")
    public void everyCategoryHasNoParent() {
        List<String> parentIds = context.api().lastResponse().texts("data", "parentId");
        assertFalse(parentIds.isEmpty(), "Expected at least one main category");
        assertTrue(parentIds.stream().allMatch("null"::equals), "Parent IDs: " + parentIds);
    }

    @Then("every category in the M1 response data has a parent")
    public void everyCategoryHasParent() {
        List<String> parentIds = context.api().lastResponse().texts("data", "parentId");
        assertFalse(parentIds.isEmpty(), "Expected at least one sub-category");
        assertTrue(parentIds.stream().noneMatch("null"::equals), "Parent IDs: " + parentIds);
    }

    @Then("the M1 category response parentId matches {string}")
    public void responseParentIdMatches(String parentName) {
        assertEquals(data.categoryId(parentName), context.api().lastResponse().number("data.parentId"));
    }

    @Then("the M1 category {string} still exists")
    public void categoryStillExists(String name) {
        assertTrue(data.existsById(name), "Expected category \"" + name + "\" to still exist");
    }

    private Map<String, Object> categoryBody(String name, Integer parentId) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return body;
    }

    /** Runs before the shared hook closes the Playwright context (higher order runs first). */
    @After(value = "@m1 and @api", order = 20000)
    public void deleteCreatedCategories() {
        data.cleanUp();
    }
}
