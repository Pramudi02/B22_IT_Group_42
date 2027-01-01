package com.group42.m5users.pages;

import com.group42.common.pages.BasePage;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

/** Only what the dashboard tests need from the Admin Sales page. */
public class SalesListPage extends BasePage {

    public SalesListPage(Page page) {
        super(page);
    }

    public void open() {
        page.navigate("/admin/sales");
    }

    public void chooseCustomerType(String option) {
        byTestId("sale-customer-type").selectOption(new SelectOption().setLabel(option));
    }

    public String summary() {
        return byTestId("list-summary").innerText();
    }
}
