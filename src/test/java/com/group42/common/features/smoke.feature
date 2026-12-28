@smoke
Feature: Smoke checks of the test setup

  Scenario: The app is running
    When the health of the app is requested
    Then the status code is 200
    And the response field "data.status" is "UP"

  Scenario: Plants can be prepared for a test
    Given these plants exist:
      | name       | price | stock |
      | smoke Fern | 5.00  | 6     |
    Then the stock of "smoke Fern" is 6

  Scenario: The client can log in
    Given the client is logged in to the Client App
    Then the page address is "/client/plants"

  Scenario: The admin can log in
    Given the admin is logged in to the Admin App
    Then the page address is "/admin/dashboard"
