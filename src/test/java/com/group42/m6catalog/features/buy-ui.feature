@m6 @ui
Feature: Buy Plant page

  Scenario Outline: The total price for <quantity> plants is <total>
    Given these plants exist:
      | name    | price   | stock   |
      | <plant> | <price> | <stock> |
    And the client is logged in to the Client App
    And the Buy Plant page of "<plant>" is open
    When the buy quantity is changed to "<quantity>"
    Then the total price on the Buy Plant page is "<total>"

    @G42-M6-UI-10
    Examples: One digit quantity
      | plant         | price | stock | quantity | total |
      | m6 Areca Palm | 7.25  | 10    | 4        | 29.00 |

    @bug @G42-M6-BUG-01
    Examples: Quantity of 10 or more
      | plant         | price | stock | quantity | total  |
      | m6 Total Palm | 12.50 | 20    | 10       | 125.00 |

  Scenario Outline: Buying <quantity> with stock <stock> shows an error
    Given these plants exist:
      | name    | price   | stock   |
      | <plant> | <price> | <stock> |
    And the client is logged in to the Client App
    And the Buy Plant page of "<plant>" is open
    When the buy quantity is changed to "<quantity>"
    And the purchase is confirmed
    Then the quantity error on the Buy Plant page is "<message>"

    @G42-M6-UI-11
    Examples: Below the lowest quantity
      | plant          | price | stock | quantity | message                         |
      | m6 Snake Plant | 9.00  | 12    | 0        | Quantity must be greater than 0 |

    @G42-M6-UI-12
    Examples: One more than the stock
      | plant       | price | stock | quantity | message                         |
      | m6 Six Fern | 5.50  | 6     | 7        | Only 6 items available in stock |

  @G42-M6-UI-13
  Scenario: The page of a sold out plant says so
    Given these plants exist:
      | name         | price | stock |
      | m6 Gone Fern | 5.00  | 0     |
    And the client is logged in to the Client App
    When the Buy Plant page of "m6 Gone Fern" is open
    Then the Buy Plant page shows the message "This plant is out of stock"

  @G42-M6-UI-14
  Scenario: A successful purchase opens My Purchases
    Given these plants exist:
      | name        | price | stock |
      | m6 Buy Fern | 15.00 | 10    |
    And the client is logged in to the Client App
    And the Buy Plant page of "m6 Buy Fern" is open
    When the buy quantity is changed to "2"
    And the purchase is confirmed
    Then My Purchases opens with the message "Purchase completed successfully."

  @G42-M6-UI-15
  Scenario: A client purchase appears in the Admin Sales list
    Given these plants exist:
      | name         | price | stock |
      | m6 Sale Fern | 11.00 | 10    |
    And the client "m6_sales01" is logged in to the Client App
    And the Buy Plant page of "m6 Sale Fern" is open
    When the purchase is confirmed
    Then My Purchases opens with the message "Purchase completed successfully."
    When the admin is logged in to the Admin App
    And "m6 Sale Fern" is searched in the Admin Sales list
    Then the Admin Sales list shows "m6 Sale Fern" with the customer "m6_sales01"
