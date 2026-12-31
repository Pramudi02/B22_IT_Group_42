@m5 @api
Feature: User Management API

  @G42-M5-API-01
  Scenario: The user list returns Client accounts only
    Given the API is used with an admin token
    When the user list API is called without parameters
    Then the status code is 200
    And the response message is "Users retrieved successfully"
    And the response field "data.page" is "1"
    And the response field "data.size" is "10"
    And the user list API returns only users with the role "CLIENT"
    And the user list API does not return "admin"

  @G42-M5-API-02
  Scenario: The newest registration is first by default
    Given the M5 clients are registered:
      | username   | full name    | email              |
      | m5_order01 | M5 Order One | m5order01@test.com |
      | m5_order02 | M5 Order Two | m5order02@test.com |
    And the API is used with an admin token
    When the user list API is called without parameters
    Then the status code is 200
    And the user list API starts with:
      | m5_order02 |
      | m5_order01 |

  @G42-M5-API-03
  Scenario: Search finds part of a username in any letter case
    Given the M5 clients are registered:
      | username   | full name      | email          |
      | m5_alpha03 | M5 Alpha Three | m5a03@test.com |
      | m5_beta03  | M5 Beta Three  | m5b03@test.com |
    And the API is used with an admin token
    When the user list API is searched for "m5_alp" in capital letters
    Then the status code is 200
    And the user list API returns only:
      | m5_alpha03 |

  @G42-M5-API-04
  Scenario: The status filter returns only Inactive users
    Given the M5 clients are registered:
      | username   | full name        | email              |
      | m5_inact04 | M5 Inactive Four | m5inact04@test.com |
      | m5_act04   | M5 Active Four   | m5act04@test.com   |
    And the M5 client "m5_inact04" is deactivated
    And the API is used with an admin token
    When the user list API is called with:
      | status | INACTIVE |
      | size   | 100      |
    Then the status code is 200
    And the user list API returns only users with the status "INACTIVE"
    And the user list API returns "m5_inact04"
    And the user list API does not return "m5_act04"

  @G42-M5-API-05
  Scenario: A sort field that is not allowed is rejected
    Given the API is used with an admin token
    When the user list API is called with:
      | sortBy | email |
    Then the status code is 400
    And the response field "success" is "false"
    And the response message is "Invalid sortBy value. Allowed: registeredDate, username"
