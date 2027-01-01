@m5 @api
Feature: Dashboard API

  @G42-M5-API-12
  Scenario: A client token cannot read the dashboard summary
    Given the API is used with a client token
    When the dashboard summary API is called
    Then the status code is 403
    And the response message is "You do not have permission to access this resource"

  @G42-M5-API-15
  Scenario: The user counts match the user list
    Given the M5 clients are registered:
      | username   | full name           | email              |
      | m5_act15   | M5 Active Fifteen   | m5act15@test.com   |
      | m5_inact15 | M5 Inactive Fifteen | m5inact15@test.com |
    And the M5 client "m5_inact15" is deactivated
    And the API is used with an admin token
    When the dashboard summary API is called
    Then the status code is 200
    And the response message is "Dashboard summary retrieved successfully"
    When the user list totals are requested for the dashboard
    Then the dashboard summary API has the same user counts as the user list
    And the dashboard summary API user total is the sum of active and inactive
