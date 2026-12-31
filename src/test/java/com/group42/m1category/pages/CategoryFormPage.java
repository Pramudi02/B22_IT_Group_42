package com.group42.m1category.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import java.util.List;

public class CategoryFormPage extends BasePage {

    public CategoryFormPage(Page page) {
        super(page);
    }

    public void openAdd() {
        page.navigate("/admin/categories/add");
        waitForForm();
    }

    public void openEdit(int categoryId) {
        page.navigate("/admin/categories/edit/" + categoryId);
        waitForForm();
    }

    public String topBarBrandText() {
        return page.locator("header.admin-topbar .navbar-brand").innerText().trim();
    }

    public void waitForForm() {
        byTestId("category-form").waitFor();
    }

    public void enterName(String name) {
        byTestId("category-name").fill(name);
    }

    public void selectNoParent() {
        byTestId("category-parent").selectOption("");
    }

    public void selectParent(String parentName) {
        byTestId("category-parent").selectOption(new SelectOption().setLabel(parentName));
    }

    public void save() {
        byTestId("category-save").click();
    }

    public void cancel() {
        byTestId("category-cancel").click();
    }

    public String nameError() {
        return byTestId("category-name-error").innerText().trim();
    }

    public List<String> parentOptionLabels() {
        return byTestId("category-parent").locator("option").allInnerTexts();
    }
}
