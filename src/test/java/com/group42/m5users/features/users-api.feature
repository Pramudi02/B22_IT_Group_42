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

  @G42-M5-API-06
  Scenario: An Active client is deactivated
    Given the M5 clients are registered:
      | username | full name  | email            |
      | m5_api06 | M5 Api Six | m5api06@test.com |
    And the API is used with an admin token
    When the user API deactivates the M5 client "m5_api06"
    Then the status code is 200
    And the response message is "User deactivated successfully."
    And the user API returns the M5 client "m5_api06" with the status "INACTIVE"

  @G42-M5-API-07
  Scenario: An Inactive client cannot be deactivated again
    Given the M5 clients are registered:
      | username | full name    | email            |
      | m5_api07 | M5 Api Seven | m5api07@test.com |
    And the M5 client "m5_api07" is deactivated
    And the API is used with an admin token
    When the user API deactivates the M5 client "m5_api07"
    Then the status code is 409
    And the response field "success" is "false"
    And the response message is "User is already inactive"
    And the M5 client "m5_api07" still has the status "INACTIVE"

  @G42-M5-API-08
  Scenario: An Inactive client is activated
    Given the M5 clients are registered:
      | username | full name    | email            |
      | m5_api08 | M5 Api Eight | m5api08@test.com |
    And the M5 client "m5_api08" is deactivated
    And the API is used with an admin token
    When the user API activates the M5 client "m5_api08"
    Then the status code is 200
    And the response message is "User activated successfully."
    And the user API returns the M5 client "m5_api08" with the status "ACTIVE"

  @G42-M5-API-09
  Scenario: An Active client cannot be activated again
    Given the M5 clients are registered:
      | username | full name   | email            |
      | m5_api09 | M5 Api Nine | m5api09@test.com |
    And the API is used with an admin token
    When the user API activates the M5 client "m5_api09"
    Then the status code is 409
    And the response field "success" is "false"
    And the response message is "User is already active"

  @G42-M5-API-10
  Scenario: The Admin account cannot be deactivated
    Given the API is used with an admin token
    When the user API deactivates the default admin
    Then the status code is 404
    And the response message is "User not found"
    # a new admin login still works
    And the API is used with an admin token

  @G42-M5-API-11
  Scenario: Deactivating a client needs a token
    Given the M5 clients are registered:
      | username | full name     | email            |
      | m5_api11 | M5 Api Eleven | m5api11@test.com |
    And the API is used without a token
    When the user API deactivates the M5 client "m5_api11"
    Then the status code is 401
    And the response message is "Authentication required"
    And the M5 client "m5_api11" still has the status "ACTIVE"

  @G42-M5-API-13
  Scenario: The token of a deactivated client stops working
    Given the M5 clients are registered:
      | username | full name       | email            |
      | m5_api13 | M5 Api Thirteen | m5api13@test.com |
    And the M5 client "m5_api13" is logged in to the API
    And the M5 client "m5_api13" is deactivated
    When the M5 client purchases are requested with the old token
    Then the status code is 401
    And the response message is "Your account is inactive. Please contact support."

  @G42-M5-API-14
  Scenario: An old token stays invalid after reactivation
    Given the M5 clients are registered:
      | username | full name       | email            |
      | m5_api14 | M5 Api Fourteen | m5api14@test.com |
    And the M5 client "m5_api14" is logged in to the API
    And the M5 client "m5_api14" is deactivated
    And the M5 client "m5_api14" is activated again
    When the M5 client purchases are requested with the old token
    Then the status code is 401
    And the response message is "Invalid or expired token"

  @bug @G42-M5-BUG-02
  Scenario: A deactivated client's token is refused by the Admin APIs
    Given the M5 clients are registered:
      | username | full name  | email            |
      | m5_bug02 | M5 Bug Two | m5bug02@test.com |
    And the M5 client "m5_bug02" is logged in to the API
    And the M5 client "m5_bug02" is deactivated
    When the user list API is called without parameters
    Then the status code is 401
    And the response message is "Your account is inactive. Please contact support."
