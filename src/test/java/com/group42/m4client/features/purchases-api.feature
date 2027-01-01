@m4 @api
Feature: My Purchases and Plant Details API

  @G42-M4-API-10
  Scenario: My Purchases requires a token
    Given the API is used without a token
    When the purchases are requested through the API
    Then the status code is 401
    And the response message is "Authentication required"

  @G42-M4-API-11
  Scenario: An invalid token is rejected
    Given the API is used with the token "m4invalidtoken"
    When the purchases are requested through the API
    Then the status code is 401
    And the response message is "Invalid or expired token"

  @G42-M4-API-12
  Scenario: An Admin token is forbidden on My Purchases
    Given the API is used with an admin token
    When the purchases are requested through the API
    Then the status code is 403
    And the response message is "You do not have permission to access this resource"

  @bug @G42-M4-API-13 @G42-M4-BUG-04
  Scenario: A client sees only their own purchases
    Given these plants exist:
      | name          | price | stock |
      | m4 Fern Plant | 12.50 | 10    |
      | m4 Cactus Pot | 8.00  | 10    |
    And "m4_buyer01" has bought 2 of "m4 Fern Plant"
    And "m4_buyer03" has bought 1 of "m4 Cactus Pot"
    And the API is used as the registered client "m4_buyer01"
    When the purchases are requested through the API
    Then the status code is 200
    And the purchases contain only "m4 Fern Plant"

  @G42-M4-API-14
  Scenario: An invalid sort direction is rejected
    Given the API is used as the registered client "m4_buyer01"
    When the purchases are requested with sort direction "up"
    Then the status code is 400
    And the response message is "Invalid sortDir value. Allowed: asc, desc"

  @G42-M4-API-15
  Scenario: An unknown plant id is not found
    Given the API is used without a token
    When the plant with id 99999 is requested through the API
    Then the status code is 404
    And the response message is "Plant not found"
