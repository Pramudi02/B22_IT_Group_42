@m5 @ui
Feature: Dashboard page

  @G42-M5-UI-12
  Scenario: A new main category and sub-category are counted
    Given the admin is logged in to the Admin App
    And the dashboard is opened and its values are kept
    And the main category "m5Dash" with the sub-categories:
      | m5Sub |
    When the dashboard is opened again
    Then the dashboard counts changed by:
      | Main categories | 1 |
      | Sub-categories  | 1 |
