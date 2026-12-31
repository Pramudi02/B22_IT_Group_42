@m3 @ui
Feature: Sales page

  Background:
    Given the admin is logged in to the Admin App

  @G42-M3-UI-01
  Scenario: The list shows the details of an admin sale
    Given these plants exist:
      | name         | price | stock |
      | m3 List Fern | 10.00 | 10    |
    And the admin has sold 2 of "m3 List Fern"
    And the Sales page is open
    When "m3 List Fern" is searched on the Sales page
    Then the Sales page shows "m3 List Fern" with quantity "2", total price "20.00" and customer "Admin"
    And the Sales page shows the sold date of "m3 List Fern" in Sri Lanka time

  @G42-M3-UI-02
  Scenario: Search finds part of a plant name in any letter case
    Given these plants exist:
      | name        | price | stock |
      | m3 Rose Pot | 5.00  | 10    |
      | m3 Mint Pot | 5.00  | 10    |
    And the admin has sold 1 of "m3 Rose Pot"
    And the admin has sold 1 of "m3 Mint Pot"
    And the Sales page is open
    When "M3 ROSE" is searched on the Sales page
    Then the Sales page lists only the sale of "m3 Rose Pot"

  Scenario Outline: The customer type <type> shows only the sale to <customer>
    Given these plants exist:
      | name           | price | stock |
      | m3 Filter Fern | 5.00  | 10    |
    And the admin has sold 1 of "m3 Filter Fern"
    And the client "m3_client01" has bought 1 of "m3 Filter Fern"
    And the Sales page is open
    When "m3 Filter Fern" is searched on the Sales page
    And the customer type "<type>" is chosen on the Sales page
    Then the Sales page lists only a sale to "<customer>"

    @G42-M3-UI-03
    Examples: Client purchases
      | type   | customer    |
      | Client | m3_client01 |

    @G42-M3-UI-04
    Examples: Admin sales
      | type  | customer |
      | Admin | Admin    |

  @G42-M3-UI-05
  Scenario: Search for a plant that was never sold
    Given the Sales page is open
    When "m3nomatch88" is searched on the Sales page
    Then the Sales page is empty with the message "No sales found"

  @G42-M3-UI-06
  Scenario: The newest sale is listed first by default
    Given these plants exist:
      | name            | price | stock |
      | m3 Order Fern A | 5.00  | 10    |
      | m3 Order Fern B | 5.00  | 10    |
    And the admin has sold 1 of "m3 Order Fern A"
    And the admin has sold 1 of "m3 Order Fern B"
    And the Sales page is open
    When "m3 Order Fern" is searched on the Sales page
    Then the Sales page lists in this order:
      | m3 Order Fern B |
      | m3 Order Fern A |

  @G42-M3-UI-14
  Scenario: A sale is deleted after the confirmation
    Given these plants exist:
      | name        | price | stock |
      | m3 Del Fern | 5.00  | 10    |
    And the admin has sold 1 of "m3 Del Fern"
    And the Sales page is open
    When "m3 Del Fern" is searched on the Sales page
    And the sale of "m3 Del Fern" is deleted and confirmed on the Sales page
    Then the Sales page shows the message "Sale deleted successfully"
    When "m3 Del Fern" is searched on the Sales page
    Then the Sales page is empty with the message "No sales found"

  @G42-M3-UI-15
  Scenario: Deleting a sale restores the stock
    Given these plants exist:
      | name            | price | stock |
      | m3 Restore Fern | 5.00  | 10    |
    And the admin has sold 4 of "m3 Restore Fern"
    And the stock of "m3 Restore Fern" is 6
    And the Sales page is open
    When "m3 Restore Fern" is searched on the Sales page
    And the sale of "m3 Restore Fern" is deleted and confirmed on the Sales page
    Then the Sales page shows the message "Sale deleted successfully"
    And the Admin Plants page shows the stock "10" for the sold plant "m3 Restore Fern"

  @bug @G42-M3-BUG-02
  Scenario: A date range in the wrong order shows an error and keeps the list
    Given these plants exist:
      | name         | price | stock |
      | m3 List Fern | 10.00 | 10    |
    And the admin has sold 1 of "m3 List Fern"
    When the Sales page is opened with "soldFrom=2026-12-20&soldTo=2026-12-10" in the address
    Then the Sold to error on the Sales page is "\"Sold to\" must be on or after \"Sold from\""
    And the Sales page lists a sale of "m3 List Fern"

  @bug @G42-M3-BUG-02
  Scenario: A date that does not exist is ignored
    Given these plants exist:
      | name         | price | stock |
      | m3 List Fern | 10.00 | 10    |
    And the admin has sold 1 of "m3 List Fern"
    When the Sales page is opened with "soldFrom=2026-02-30" in the address
    Then the Sales page lists a sale of "m3 List Fern"
    And the Sales page shows the message ""

  @bug @G42-M3-BUG-03
  Scenario: A page size above the limit falls back to 10
    Given these plants exist:
      | name         | price | stock |
      | m3 List Fern | 10.00 | 20    |
    And the admin has made 11 sales of "m3 List Fern"
    When the Sales page is opened with "size=101" in the address
    Then the Sales page lists 10 sales
    And the Sales page shows the message ""
