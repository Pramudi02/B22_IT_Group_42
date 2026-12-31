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
