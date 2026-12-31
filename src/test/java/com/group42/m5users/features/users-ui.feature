@m5 @ui
Feature: Users page

  @G42-M5-UI-01
  Scenario: A Guest is redirected to the Admin login page
    When the users page is opened from the address bar
    Then the page address is "/admin/login"
    And the user list is not shown on the page

  @G42-M5-UI-02
  Scenario: Admin accounts are not listed
    Given the admin is logged in to the Admin App
    When the users page is opened from the address bar
    And the user list pages are all read with the Next button
    Then the user list pages include "user"
    And the user list pages do not include "admin"

  @G42-M5-UI-03
  Scenario: The row of an Active user shows the details and only Deactivate
    Given the M5 clients are registered:
      | username    | full name       | email               |
      | m5_client03 | M5 Client Three | m5client03@test.com |
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    When the users page is searched for "m5_client03"
    Then the user list row of "m5_client03" has the full name "M5 Client Three" and the email "m5client03@test.com"
    And the user list row of "m5_client03" has today's Sri Lanka date as the registered date
    And the user list row of "m5_client03" has a green "Active" badge
    And the user list row of "m5_client03" has only the action "Deactivate"
