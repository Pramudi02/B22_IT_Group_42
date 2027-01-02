@m3 @api
Feature: Sales API

  @G42-M3-API-01
  Scenario: The sales list uses the default paging
    Given these plants exist:
      | name        | price | stock |
      | m3 Api Fern | 5.00  | 10    |
    And the admin has sold 1 of "m3 Api Fern"
    And the API is used with an admin token
    When the sales API list is requested
    Then the status code is 200
    And the response field "data.page" is "1"
    And the response field "data.size" is "10"
    And the sales API list contains a sale of "m3 Api Fern"

  @G42-M3-API-02
  Scenario: Search finds part of a plant name in any letter case
    Given these plants exist:
      | name         | price | stock |
      | m3 Tulip Pot | 5.00  | 10    |
      | m3 Daisy Pot | 5.00  | 10    |
    And the admin has sold 1 of "m3 Tulip Pot"
    And the admin has sold 1 of "m3 Daisy Pot"
    And the API is used with an admin token
    When the sales API list is searched for "M3 TUL"
    Then the status code is 200
    And the sales API list contains only the sale of "m3 Tulip Pot"

  @G42-M3-API-03
  Scenario: The customer type Client returns only client purchases
    Given these plants exist:
      | name           | price | stock |
      | m3 Filter Fern | 5.00  | 10    |
    And the admin has sold 1 of "m3 Filter Fern"
    And the client "m3_client01" has bought 1 of "m3 Filter Fern"
    And the API is used with an admin token
    When the sales API list is searched for "m3 Filter Fern" with the customer type "CLIENT"
    Then the status code is 200
    And the sales API list contains only a purchase of the customer "m3_client01"

  @G42-M3-API-04
  Scenario: An invalid sort direction is rejected
    Given the API is used with an admin token
    When the sales API list is requested with "sortDir" set to "up"
    Then the status code is 400
    And the response message is "Invalid sortDir value. Allowed: asc, desc"

  @G42-M3-API-05
  Scenario: Only plants with stock can be sold
    Given these plants exist:
      | name          | price | stock |
      | m3 Zero Fern  | 5.00  | 0     |
      | m3 Stock Fern | 5.00  | 10    |
    And the API is used with an admin token
    When the plants in stock are requested from the sales API
    Then the status code is 200
    And the plants in stock include "m3 Stock Fern" but not "m3 Zero Fern"

  @G42-M3-API-06
  Scenario: The total price is the unit price times the quantity
    Given these plants exist:
      | name          | price | stock |
      | m3 Order Fern | 12.50 | 8     |
    And the API is used with an admin token
    When 2 of "m3 Order Fern" are sold through the sales API
    Then the status code is 201
    And the total price of the sale in the sales API is 25.00

  @G42-M3-API-07
  Scenario: A sale reduces the stock
    Given these plants exist:
      | name         | price | stock |
      | m3 Down Fern | 5.00  | 10    |
    And the API is used with an admin token
    When 3 of "m3 Down Fern" are sold through the sales API
    Then the status code is 201
    And the stock of "m3 Down Fern" is 7

  Scenario Outline: Selling <quantity> with stock <stock> is rejected
    Given these plants exist:
      | name    | price | stock   |
      | <plant> | 5.00  | <stock> |
    And the API is used with an admin token
    When <quantity> of "<plant>" are sold through the sales API
    Then the status code is <status>
    And the response field "<field>" is "<message>"

    @G42-M3-API-08
    Examples: Below the lowest quantity
      | plant       | stock | quantity | status | field           | message                         |
      | m3 Qty Fern | 10    | 0        | 400    | errors.quantity | Quantity must be greater than 0 |

    @G42-M3-API-09
    Examples: One more than the stock
      | plant         | stock | quantity | status | field           | message                         |
      | m3 Short Fern | 3     | 4        | 400    | errors.quantity | Only 3 items available in stock |

    @G42-M3-API-10
    Examples: Sold out
      | plant         | stock | quantity | status | field   | message                    |
      | m3 Empty Fern | 0     | 1        | 409    | message | This plant is out of stock |

  @G42-M3-API-11
  Scenario: A sale without a plant is rejected
    Given the API is used with an admin token
    When a sale without a plant is sent to the sales API
    Then the status code is 400
    And the response field "errors.plantId" is "Plant is required"

  @G42-M3-API-12
  Scenario: Deleting a sale restores the stock
    Given these plants exist:
      | name            | price | stock |
      | m3 Restore Fern | 5.00  | 10    |
    And the admin has sold 4 of "m3 Restore Fern"
    And the stock of "m3 Restore Fern" is 6
    And the API is used with an admin token
    When the sale of "m3 Restore Fern" is deleted through the sales API
    Then the status code is 200
    And the response message is "Sale deleted successfully"
    And the stock of "m3 Restore Fern" is 10

  @G42-M3-API-13
  Scenario: Deleting an unknown sale is rejected
    Given the API is used with an admin token
    When the sale with the ID 99999 is deleted through the sales API
    Then the status code is 404
    And the response message is "Sale not found"

  Scenario Outline: Reading the sales list <access> is refused
    Given the API is used <access>
    When the sales API list is requested
    Then the status code is <status>
    And the response message is "<message>"

    @G42-M3-API-14
    Examples: Not logged in
      | access          | status | message                 |
      | without a token | 401    | Authentication required |

    @G42-M3-API-15
    Examples: Client account
      | access              | status | message                                           |
      | with a client token | 403    | You do not have permission to access this resource |

  @bug @G42-M3-BUG-01
  Scenario: Deleting a client purchase restores the stock
    Given these plants exist:
      | name            | price | stock |
      | m3 Restore Fern | 12.50 | 10    |
    And the client "m3_client01" has bought 3 of "m3 Restore Fern"
    And the API is used with an admin token
    When the sale of "m3 Restore Fern" is deleted through the sales API
    Then the status code is 200
    And the stock of "m3 Restore Fern" is 10
