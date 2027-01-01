package com.group42.m4client.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.common.support.TestData;
import com.group42.m4client.api.ClientApi;
import com.group42.m4client.pages.HeaderBar;
import com.group42.m4client.pages.PurchasesPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PurchasesUiSteps {

    private final TestData data;
    private final Page page;
    private final ClientApi client;
    private final PurchasesPage purchases;
    private final HeaderBar header;

    public PurchasesUiSteps(TestContext context, TestData data) {
        this.data = data;
        this.page = context.page();
        this.client = new ClientApi(context.api());
        this.purchases = new PurchasesPage(page);
        this.header = new HeaderBar(page);
    }

    @When("My Purchases is opened")
    public void open() {
        purchases.open();
    }

    @Then("purchase row {int} shows {string} with quantity {string}, unit price {string} and total {string}")
    public void row(int number, String plant, String quantity, String unitPrice, String total) {
        Check.eventually(page, List.of(data.plantName(plant), quantity, unitPrice, total),
                () -> purchases.row(number - 1));
    }

    @Then("the purchase date of {string} is shown in Sri Lanka time")
    public void sriLankaTime(String plant) {
        String expected = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.UK)
                .withZone(ZoneId.of("Asia/Colombo"))
                .format(Instant.parse(purchaseDateFromApi(data.plantName(plant))));
        Check.eventually(page, expected, () -> purchases.purchaseDate(data.plantName(plant)));
    }

    @Then("My Purchases shows the message {string}")
    public void emptyMessage(String expected) {
        Check.eventually(page, expected, purchases::emptyMessage);
    }

    @Then("the Client login page is shown")
    public void loginShown() {
        page.waitForURL(url -> url.contains("/client/login"));
        assertTrue(page.getByTestId("login-form").isVisible());
    }

    @Then("the header shows the user {string} with My Purchases and Logout")
    public void loggedInHeader(String username) {
        Check.eventually(page, username, header::username);
        assertEquals(List.of(true, true), List.of(header.shows("My Purchases"), header.shows("Logout")));
    }

    @Then("the header has no Login or Register link")
    public void noGuestLinks() {
        assertFalse(header.shows("Login"));
        assertFalse(header.shows("Register"));
    }

    private String purchaseDateFromApi(String plantName) {
        for (JsonElement item : client.purchases(Map.of()).find("data.content").getAsJsonArray()) {
            if (item.getAsJsonObject().get("plantName").getAsString().equals(plantName)) {
                return item.getAsJsonObject().get("purchaseDate").getAsString();
            }
        }
        throw new IllegalStateException("No purchase of " + plantName);
    }
}
