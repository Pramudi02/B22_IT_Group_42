@m5 @ui
Feature: Users page

  @G42-M5-UI-01
  Scenario: A Guest is redirected to the Admin login page
    When the users page is opened from the address bar
    Then the page address is "/admin/login"
    And the user list is not shown on the page
