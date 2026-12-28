@m6 @api
Feature: Buy Plant API

  @G42-M6-API-08
  Scenario: Buy info returns the exact stock
    Given these plants exist:
      | name         | price | stock |
      | m6 Info Fern | 9.50  | 8     |
    And the API is used with a client token
    When the buy info of "m6 Info Fern" is requested
    Then the status code is 200
    And the response field "data.availableStock" is "8"

  @G42-M6-API-09
  Scenario: The total price is the unit price times the quantity
    Given these plants exist:
      | name            | price | stock |
      | m6 Rubber Plant | 4.75  | 9     |
    And the API is used with a client token
    When 3 of "m6 Rubber Plant" are bought through the API
    Then the status code is 201
    And the response field "data.totalPrice" is "14.25"

  Scenario Outline: Buying <quantity> with stock <stock> is rejected
    Given these plants exist:
      | name    | price | stock   |
      | <plant> | 6.00  | <stock> |
    And the API is used with a client token
    When <quantity> of "<plant>" are bought through the API
    Then the status code is <status>
    And the response field "<field>" is "<message>"

    @G42-M6-API-10
    Examples: More than the stock
      | plant          | stock | quantity | status | field           | message                         |
      | m6 Money Plant | 2     | 3        | 400    | errors.quantity | Only 2 items available in stock |

    @G42-M6-API-11
    Examples: Sold out
      | plant        | stock | quantity | status | field   | message                    |
      | m6 Bare Fern | 0     | 1        | 409    | message | This plant is out of stock |

    @G42-M6-API-15
    Examples: Not a whole number
      | plant      | stock | quantity | status | field           | message                         |
      | m6 Ivy Pot | 10    | 2.5      | 400    | errors.quantity | Quantity must be a whole number |

  Scenario Outline: Buying <access> is refused
    Given these plants exist:
      | name    | price | stock |
      | <plant> | 5.00  | 5     |
    And the API is used <access>
    When 1 of "<plant>" is bought through the API
    Then the status code is <status>
    And the response message is "<message>"

    @G42-M6-API-12
    Examples: Admin account
      | plant         | access              | status | message                                           |
      | m6 Admin Fern | with an admin token | 403    | You do not have permission to access this resource |

    @G42-M6-API-13
    Examples: Not logged in
      | plant           | access          | status | message                 |
      | m6 NoToken Fern | without a token | 401    | Authentication required |

  @bug @G42-M6-BUG-03
  Scenario: A purchase reduces the stock
    Given these plants exist:
      | name          | price | stock |
      | m6 Stock Fern | 5.00  | 10    |
    And the API is used with a client token
    When 3 of "m6 Stock Fern" are bought through the API
    Then the status code is 201
    And the stock of "m6 Stock Fern" is 7
