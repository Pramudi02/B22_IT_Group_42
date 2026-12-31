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

  @G42-M5-UI-13
  Scenario: Low stock counts plants with 0 to 4 in stock
    Given the admin is logged in to the Admin App
    And the dashboard is opened and its values are kept
    And these plants exist:
      | name         | price | stock |
      | m5 Zero Fern | 5.00  | 0     |
      | m5 Four Fern | 5.00  | 4     |
      | m5 Five Fern | 5.00  | 5     |
    When the dashboard is opened again
    Then the dashboard counts changed by:
      | Total plants | 3 |
      | Low stock    | 2 |
