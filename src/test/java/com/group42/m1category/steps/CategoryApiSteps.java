package com.group42.m1category.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group42.common.support.TestContext;
import com.group42.m1category.api.CategoryApi;
import com.group42.m1category.api.CategoryData;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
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

    @When("the category list is searched for {string}")
    public void searchCategoryList(String text) {
        categories.list(Map.of("search", text));
    }

    @Then("the category list contains only {string}")
    public void listContainsOnly(String name) {
        assertEquals(List.of(name), context.api().lastResponse().texts("data.content", "name"));
    }

    /** Runs before the shared hook closes the Playwright context (higher order runs first). */
    @After(value = "@m1 and @api", order = 20000)
    public void deleteCreatedCategories() {
        data.cleanUp();
    }
}
