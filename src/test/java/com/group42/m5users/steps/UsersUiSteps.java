package com.group42.m5users.steps;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group42.common.support.Check;
import com.group42.common.support.TestContext;
import com.group42.m5users.api.M5Clients;
import com.group42.m5users.pages.UsersPage;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UsersUiSteps {

    private static final Map<String, String> BADGE_CLASSES =
            Map.of("green", "text-bg-success", "grey", "text-bg-secondary");

    private final M5Clients clients;
    private final Page page;
    private final UsersPage users;
    private List<String> allUsernames;

    public UsersUiSteps(TestContext context, M5Clients clients) {
        this.clients = clients;
        this.page = context.page();
        this.users = new UsersPage(page);
    }

    @When("the users page is opened from the address bar")
    public void open() {
        users.open();
    }

    @When("the user list pages are all read with the Next button")
    public void readAllPages() {
        allUsernames = users.usernamesOnAllPages();
    }

    @When("the users page is searched for {string}")
    public void search(String text) {
        users.search(clients.realName(text));
    }

    @When("the users page is searched in capital letters for {string} without the {string}")
    public void searchInCapitals(String text, String prefix) {
        users.search(clients.realName(text).substring(prefix.length()).toUpperCase());
    }

    @When("the users page status filter is changed to {string}")
    public void chooseStatus(String option) {
        users.chooseStatus(option);
    }

    @When("the user list button Deactivate of {string} is clicked")
    public void clickDeactivate(String username) {
        users.clickDeactivate(clients.realName(username));
    }

    @When("the user list button Activate of {string} is clicked")
    public void clickActivate(String username) {
        users.clickActivate(clients.realName(username));
    }

    @When("the users page dialog button Deactivate is clicked")
    public void confirmDialog() {
        users.confirmDialog();
    }

    @When("the users page dialog button Cancel is clicked")
    public void cancelDialog() {
        users.cancelDialog();
    }

    @When("the users page is reloaded")
    public void reload() {
        users.reload();
    }

    @Then("the users page shows no dialog")
    public void noDialog() {
        assertFalse(users.dialogShown(), "A dialog is open");
    }

    @Then("the users page dialog has the title {string}")
    public void dialogTitle(String expected) {
        Check.eventually(page, expected, users::dialogTitle);
    }

    @Then("the users page dialog for {string} has the text {string}")
    public void dialogText(String username, String text) {
        String expected = text.replace(username, clients.realName(username));
        Check.eventually(page, expected, users::dialogMessage);
    }

    @Then("the users page dialog has the buttons:")
    public void dialogButtons(List<String> expected) {
        Check.eventually(page, expected, users::dialogButtons);
    }

    @Then("the users page shows the alert {string}")
    public void alert(String expected) {
        Check.eventually(page, expected, users::alertText);
    }

    @Then("the users page shows no alert")
    public void noAlert() {
        Check.eventually(page, "", users::alertText);
    }

    @Then("the user list on the page includes {string}")
    public void includes(String username) {
        Check.eventually(page, true, () -> users.usernames().contains(clients.realName(username)));
    }

    @Then("the user list on the page does not include {string}")
    public void doesNotInclude(String username) {
        Check.eventually(page, false, () -> users.usernames().contains(clients.realName(username)));
    }

    @Then("the user list on the page has a {word} {string} badge in every row")
    public void badgeInEveryRow(String colour, String status) {
        List<String> expected = Collections.nCopies(users.usernames().size(), status);
        Check.eventually(page, expected, () -> users.statusesWithClass(BADGE_CLASSES.get(colour)));
    }

    @Then("the users page shows the message {string}")
    public void emptyMessage(String expected) {
        Check.eventually(page, expected, users::emptyMessage);
    }

    @Then("the user list on the page has no users")
    public void noUsers() {
        Check.eventually(page, List.of(), users::usernames);
    }

    @Then("the users page summary line is empty")
    public void emptySummary() {
        Check.eventually(page, "", users::summary);
    }

    @Then("the user list on the page shows only:")
    public void showsOnly(List<String> usernames) {
        Check.eventually(page, usernames.stream().map(clients::realName).toList(), users::usernames);
    }

    @Then("the user list row of {string} has the full name {string} and the email {string}")
    public void rowDetails(String username, String fullName, String email) {
        String user = clients.realName(username);
        Check.eventually(page, fullName, () -> users.fullName(user));
        Check.eventually(page, clients.realName(email), () -> users.email(user));
    }

    @Then("the user list row of {string} has today's Sri Lanka date as the registered date")
    public void rowDate(String username) {
        String today = LocalDate.now(ZoneId.of("Asia/Colombo"))
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH));
        Check.eventually(page, today, () -> users.registeredDate(clients.realName(username)));
    }

    @Then("the user list row of {string} has a {word} {string} badge")
    public void rowBadge(String username, String colour, String status) {
        String user = clients.realName(username);
        Check.eventually(page, status, () -> users.status(user));
        String classes = users.statusClasses(user);
        assertTrue(classes.contains(BADGE_CLASSES.get(colour)), "The badge is not " + colour + ": " + classes);
    }

    @Then("the user list row of {string} has only the action {string}")
    public void rowAction(String username, String action) {
        Check.eventually(page, List.of(action), () -> users.actions(clients.realName(username)));
    }

    @Then("the user list pages include {string}")
    public void pagesInclude(String username) {
        assertTrue(allUsernames.contains(username), username + " is not in " + allUsernames);
    }

    @Then("the user list pages do not include {string}")
    public void pagesDoNotInclude(String username) {
        assertFalse(allUsernames.contains(username), username + " is in " + allUsernames);
    }

    @Then("the user list is not shown on the page")
    public void listNotShown() {
        Check.eventually(page, false, users::listShown);
    }
}
