@m3 @ui
Feature: Sell Plant page

  Background:
    Given the admin is logged in to the Admin App

  @G42-M3-UI-07
  Scenario: Only plants with stock can be selected
    Given these plants exist:
      | name          | price | stock |
      | m3 Zero Fern  | 5.00  | 0     |
      | m3 Stock Fern | 5.00  | 10    |
    When the Sell Plant page is open
    Then the Sell Plant page offers "m3 Stock Fern" but not "m3 Zero Fern"

  @G42-M3-UI-08
  Scenario: The total price follows the quantity
    Given these plants exist:
      | name          | price | stock |
      | m3 Total Fern | 12.50 | 10    |
    And the Sell Plant page is open
    When "m3 Total Fern" is selected on the Sell Plant page
    And the quantity "3" is entered on the Sell Plant page
    Then the summary on the Sell Plant page is "Unit price 12.50 × 3 = Total 37.50"

  @G42-M3-UI-09
  Scenario: A valid sale is recorded
    Given these plants exist:
      | name         | price | stock |
      | m3 Sell Fern | 15.00 | 10    |
    And the Sell Plant page is open
    When "m3 Sell Fern" is selected on the Sell Plant page
    And the quantity "2" is entered on the Sell Plant page
    And Sell is clicked on the Sell Plant page
    Then the page address is "/admin/sales"
    And the Sales page shows the message "Sale completed successfully"
    When "m3 Sell Fern" is searched on the Sales page
    Then the Sales page shows "m3 Sell Fern" with quantity "2", total price "30.00" and customer "Admin"

  @G42-M3-UI-10
  Scenario: A sale reduces the stock
    Given these plants exist:
      | name               | price | stock |
      | m3 Stock Down Fern | 5.00  | 10    |
    And the Sell Plant page is open
    When "m3 Stock Down Fern" is selected on the Sell Plant page
    And the quantity "3" is entered on the Sell Plant page
    And Sell is clicked on the Sell Plant page
    Then the Sales page shows the message "Sale completed successfully"
    And the Admin Plants page shows the stock "7" for the sold plant "m3 Stock Down Fern"

  Scenario Outline: Selling <quantity> with stock <stock> shows an error
    Given these plants exist:
      | name    | price   | stock   |
      | <plant> | <price> | <stock> |
    And the Sell Plant page is open
    When "<plant>" is selected on the Sell Plant page
    And the quantity "<quantity>" is entered on the Sell Plant page
    And Sell is clicked on the Sell Plant page
    Then the quantity error on the Sell Plant page is "<message>"
    And no sale is recorded from the Sell Plant page
    And the stock of "<plant>" is <stock>

    @G42-M3-UI-11
    Examples: Below the lowest quantity
      | plant       | price | stock | quantity | message                         |
      | m3 Qty Fern | 8.00  | 10    | 0        | Quantity must be greater than 0 |

    @G42-M3-UI-12
    Examples: One more than the stock
      | plant        | price | stock | quantity | message                         |
      | m3 Four Fern | 6.00  | 4     | 5        | Only 4 items available in stock |

  @G42-M3-UI-13
  Scenario: A sale without a plant is rejected
    Given the Sell Plant page is open
    When the quantity "1" is entered on the Sell Plant page
    And Sell is clicked on the Sell Plant page
    Then the plant error on the Sell Plant page is "Plant is required"
    And no sale is recorded from the Sell Plant page
