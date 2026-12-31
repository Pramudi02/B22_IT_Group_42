package com.group42.m1category.steps;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.api.ApiResponse;
import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.m1category.api.CategoryData;
import com.group42.m1category.pages.CategoryFormPage;
import com.group42.m1category.pages.CategoryListPage;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.ViewportSize;
import io.cucumber.java.After;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.function.Executable;

public class CategoryUiSteps {

    private final Page page;
    private final CategoryData data;
    private final CategoryListPage listPage;
    private final CategoryFormPage formPage;
    private ApiResponse lastListApiResponse;

    public CategoryUiSteps(TestContext context, CategoryData data) {
        this.page = context.page();
        this.data = data;
        this.listPage = new CategoryListPage(page);
        this.formPage = new CategoryFormPage(page);
        trackBrowserCreatedCategories();
    }

    @When("the M1 category list page is opened")
    public void openCategoryList() {
        listPage.open();
    }

    @When("the M1 category list page is opened with query {string}")
    public void openCategoryListWithQuery(String query) {
        lastListApiResponse = listPage.openWithQueryAndCaptureApiResponse(query);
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

    @When("Reset is clicked on the M1 category list page")
    public void clickReset() {
        listPage.clickReset();
    }

    @When("the M1 add category page is opened")
    public void openAddCategory() {
        formPage.openAdd();
    }

    @When("the M1 category form is submitted with name {string} and no parent")
    public void submitFormWithNoParent(String name) {
        formPage.enterName(name);
        formPage.selectNoParent();
        formPage.save();
    }

    @When("the M1 category form is submitted with name {string} and parent {string}")
    public void submitFormWithParent(String name, String parentName) {
        formPage.enterName(name);
        formPage.selectParent(parentName);
        formPage.save();
    }

    @When("the M1 category form is cancelled after entering name {string} and no parent")
    public void cancelFormWithNoParent(String name) {
        formPage.enterName(name);
        formPage.selectNoParent();
        formPage.cancel();
    }

    @When("Edit is clicked for {string} on the M1 category list page")
    public void clickEdit(String name) {
        listPage.clickEdit(name);
    }

    @When("{string} is deleted and confirmed on the M1 category list page")
    public void deleteAndConfirm(String name) {
        listPage.clickDelete(name);
        listPage.confirmDelete();
    }

    @Then("the M1 edit category page opens for {string}")
    public void editPageOpensFor(String name) {
        String expectedPath = "/admin/categories/edit/" + data.categoryId(name);
        Check.eventually(page, expectedPath, () -> URI.create(page.url()).getPath());
        formPage.waitForForm();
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

    @Then("the M1 category list page resets cleanly and parent filter {string} shows {string}")
    public void resetsCleanlyAndParentFilterShows(String parentName, String expectedChild) {
        List<String> expectedAll = List.of("m1 Indoor", "m1 Garden", "m1 Cactus", "m1 Roses");
        Check.eventually(page, true, () -> listPage.categoryNames().containsAll(expectedAll));
        String searchAfterReset = listPage.searchInputValue();
        String parentAfterReset = listPage.selectedParentLabel();
        String sortAfterReset = listPage.idSortOrder();
        String urlAfterReset = listPage.currentUrl();
        List<String> namesAfterReset = listPage.categoryNames();

        listPage.filterByParent(parentName);
        page.waitForCondition(() -> listPage.currentUrl().contains("parentId="));
        page.waitForCondition(() -> !listPage.categoryNames().contains("m1 Indoor"));
        List<String> namesAfterFilter = listPage.categoryNames();
        String urlAfterFilter = listPage.currentUrl();

        assertAll(
                () -> assertEquals("", searchAfterReset, "Search box should be cleared after Reset"),
                () -> assertEquals("All", parentAfterReset, "Parent filter should reset to All"),
                () -> assertEquals("ascending", sortAfterReset, "ID ascending sort should be restored"),
                () -> assertFalse(urlAfterReset.contains("page="), "Page 1 should be shown: " + urlAfterReset),
                () -> assertTrue(namesAfterReset.containsAll(expectedAll), "All 4 categories should be listed"),
                () -> assertTrue(namesAfterFilter.contains(expectedChild),
                        "Selecting " + parentName + " after Reset should display " + expectedChild
                                + " (actual rows: " + namesAfterFilter + ", url: " + urlAfterFilter + ")")
        );
    }

    @Then("the M1 category list page loads the 4 test categories without an error alert")
    public void loadsCategoriesWithoutErrorAlert() {
        List<String> expectedAll = List.of("m1 Indoor", "m1 Garden", "m1 Cactus", "m1 Roses");
        String alert = listPage.alertText();
        List<String> names = listPage.categoryNames();
        String tableBody = listPage.tableBodyText();
        String apiDetails = "HTTP " + lastListApiResponse.status() + " " + lastListApiResponse.body();
        assertAll(
                () -> assertEquals("", alert,
                        "Invalid size should fall back to default without error alert (API: " + apiDetails + ")"),
                () -> assertTrue(names.containsAll(expectedAll),
                        "Expected the 4 categories to be displayed (actual rows: " + names
                                + ", table: \"" + tableBody + "\", API: " + apiDetails + ")"),
                () -> assertEquals("10", lastListApiResponse.text("data.size"),
                        "Invalid size should fall back to default page size 10 (API: " + apiDetails + ")")
        );
    }

    @Then("the M1 admin top bar displays {string} across category pages on desktop and mobile viewports for {string}")
    public void adminTopBarDisplays(String expectedBrand, String editCategoryName) {
        int editId = data.categoryId(editCategoryName);
        ViewportSize originalViewport = page.viewportSize();
        Map<String, String> observed = new LinkedHashMap<>();
        try {
            for (int[] size : new int[][] {{1280, 800}, {480, 800}}) {
                String viewportLabel = size[0] + "px";
                page.setViewportSize(size[0], size[1]);

                listPage.open();
                observed.put("/admin/categories (" + viewportLabel + ")", listPage.topBarBrandText());

                formPage.openAdd();
                observed.put("/admin/categories/add (" + viewportLabel + ")", formPage.topBarBrandText());

                formPage.openEdit(editId);
                observed.put("/admin/categories/edit/" + editId + " (" + viewportLabel + ")", formPage.topBarBrandText());
            }
        } finally {
            if (originalViewport != null) {
                page.setViewportSize(originalViewport.width, originalViewport.height);
            }
        }
        List<Executable> checks = observed.entrySet().stream()
                .<Executable>map(entry -> () -> assertEquals(expectedBrand, entry.getValue(),
                        "Top bar brand on " + entry.getKey()))
                .toList();
        assertAll(checks);
    }

    @Then("the M1 category page alert is {string}")
    public void pageAlertIs(String expected) {
        Check.eventually(page, expected, listPage::alertText);
    }

    @Then("the M1 category list page shows {string} with parent {string}")
    public void showsCategoryWithParent(String name, String expectedParent) {
        Check.eventually(page, true, () -> listPage.categoryNames().contains(name));
        Check.eventually(page, expectedParent, () -> listPage.parentOf(name));
    }

    @Then("the M1 category name error is {string}")
    public void categoryNameErrorIs(String expected) {
        Check.eventually(page, expected, formPage::nameError);
    }

    @Then("the M1 parent dropdown lists only main categories including {string} and not {string}")
    public void parentDropdownListsOnlyMain(String mainName, String subName) {
        List<String> expectedMains = data.mainCategoryNames().stream().sorted().toList();
        Check.eventually(page, expectedMains, () -> formPage.parentOptionLabels().stream()
                .skip(1)
                .sorted()
                .toList());
        List<String> options = formPage.parentOptionLabels();
        assertTrue(options.contains(mainName), "Expected main category " + mainName + " in " + options);
        assertFalse(options.contains(subName), "Did not expect sub-category " + subName + " in " + options);
        assertEquals(expectedMains, options.stream().skip(1).sorted().toList());
    }

    /** Runs before the shared hook closes the Playwright context (higher order runs first). */
    @After(value = "@m1 and @ui", order = 20000)
    public void deleteCreatedCategories() {
        data.cleanUp();
    }

    private void trackBrowserCreatedCategories() {
        page.route("**/api/admin/categories", route -> {
            if ("POST".equals(route.request().method())) {
                APIResponse apiResponse = route.fetch();
                if (apiResponse.status() == 201) {
                    data.trackCreated(new ApiResponse(apiResponse.status(), apiResponse.text()));
                }
                route.fulfill(new Route.FulfillOptions().setResponse(apiResponse));
            } else {
                route.resume();
            }
        });
    }
}
