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
    When the dashboard check opens the Categories list
    Then the dashboard category counts match the Categories list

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

  @G42-M5-UI-13 @bug @G42-M2-BUG-01
  Scenario: Low stock equals the number of Low badges on the plants page
    Given the admin is logged in to the Admin App
    And these plants exist:
      | name         | price | stock |
      | m5 Four Fern | 5.00  | 4     |
      | m5 Five Fern | 5.00  | 5     |
    When the dashboard is opened again
    And the dashboard check opens the Plants list
    Then the dashboard low stock count matches the Low badges in the Plants list

  @G42-M5-UI-14
  Scenario: Sales total and revenue include Admin sales and Client purchases
    Given the admin is logged in to the Admin App
    And the dashboard is opened and its values are kept
    And these plants exist:
      | name          | price | stock |
      | m5 Dash Plant | 12.50 | 10    |
    And the M5 clients are registered:
      | username    | full name          | email               |
      | m5_client14 | M5 Client Fourteen | m5client14@test.com |
    And the M5 admin sells 2 of "m5 Dash Plant"
    And the M5 client "m5_client14" buys 1 of "m5 Dash Plant"
    When the dashboard is opened again
    Then the dashboard counts changed by:
      | Total sales | 2 |
    And the dashboard total revenue changed by "37.50"
    When the dashboard check opens the Sales list with the customer type "All"
    Then the dashboard count "Total sales" equals the total in the Sales list summary

  @G42-M5-UI-15
  Scenario: Client Users counts follow a deactivation
    Given the M5 clients are registered:
      | username    | full name         | email               |
      | m5_client15 | M5 Client Fifteen | m5client15@test.com |
    And the admin is logged in to the Admin App
    And the dashboard is opened and its values are kept
    And the M5 client "m5_client15" is deactivated
    When the dashboard is opened again
    Then the dashboard counts changed by:
      | Total users    | 0  |
      | Active users   | -1 |
      | Inactive users | 1  |
    When the users page is opened from the address bar
    And the users page status filter is changed to "All"
    Then the dashboard count "Total users" equals the total in the user list summary

  @bug @G42-M5-BUG-03
  Scenario: The "View users" link of the Client Users card opens the users page
    Given the admin is logged in to the Admin App
    And the dashboard is open
    When the dashboard link View users is clicked
    Then the page address is "/admin/users"
