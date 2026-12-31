package com.group42.m1category.steps;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.m1category.api.CategoryData;
import com.group42.m1category.pages.CategoryListPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;

public class CategoryUiSteps {

    private final Page page;
    private final CategoryData data;
    private final CategoryListPage listPage;

    public CategoryUiSteps(TestContext context, CategoryData data) {
        this.page = context.page();
        this.data = data;
        this.listPage = new CategoryListPage(page);
    }

    @When("the M1 category list page is opened")
    public void openCategoryList() {
        listPage.open();
    }

    @When("{string} is searched on the M1 category list page")
    public void searchCategoryList(String text) {
        listPage.search(text);
    }

    @When("the M1 category list page is filtered by parent {string}")
    public void filterByParent(String parentName) {
        listPage.filterByParent(parentName);
    }

    @When("the M1 category list page is sorted by Name descending")
    public void sortByNameDescending() {
        listPage.sortByNameDescending();
    }

    @Then("the M1 category list page shows only {string}")
    public void showsOnly(String name) {
        Check.eventually(page, List.of(name), listPage::categoryNames);
    }

    @Then("the M1 category list page shows only sub-categories of {string} including {string}")
    public void showsOnlySubCategoriesOf(String parentName, String expectedChild) {
        Check.eventually(page, true, () -> {
            List<String> names = listPage.categoryNames();
            List<String> parents = listPage.parentNames();
            return names.contains(expectedChild)
                    && !parents.isEmpty()
                    && parents.stream().allMatch(parentName::equals);
        });
    }

    @Then("the M1 category list page names are in descending alphabetical order including {string} before {string}")
    public void namesInDescendingOrder(String first, String second) {
        Check.eventually(page, true, () -> {
            List<String> names = listPage.categoryNames();
            List<String> sorted = names.stream()
                    .sorted(String.CASE_INSENSITIVE_ORDER.reversed())
                    .toList();
            return names.equals(sorted)
                    && names.indexOf(first) >= 0
                    && names.indexOf(second) >= 0
                    && names.indexOf(first) < names.indexOf(second);
        });
        assertTrue(listPage.categoryNames().contains(first));
    }

    @Then("the M1 category list page shows the empty message {string}")
    public void showsEmptyMessage(String expected) {
        Check.eventually(page, expected, listPage::emptyMessage);
    }

    /** Runs before the shared hook closes the Playwright context (higher order runs first). */
    @After(value = "@m1 and @ui", order = 20000)
    public void deleteCreatedCategories() {
        data.cleanUp();
    }
}
