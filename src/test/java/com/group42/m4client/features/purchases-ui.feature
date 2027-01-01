@m4 @ui
Feature: My Purchases page and header

  @G42-M4-UI-12
  Scenario: Own purchases are listed newest first
    Given these plants exist:
      | name          | price | stock |
      | m4 Fern Plant | 12.50 | 10    |
      | m4 Cactus Pot | 8.00  | 10    |
    And "m4_buyer01" has bought 2 of "m4 Fern Plant"
    And "m4_buyer01" has bought 1 of "m4 Cactus Pot"
    And the client "m4_buyer01" is logged in to the Client App
    When My Purchases is opened
    Then purchase row 1 shows "m4 Cactus Pot" with quantity "1", unit price "8.00" and total "8.00"
    And purchase row 2 shows "m4 Fern Plant" with quantity "2", unit price "12.50" and total "25.00"

  @bug @G42-M4-UI-13 @G42-M4-BUG-04
  Scenario: A client without purchases sees a message
    Given these plants exist:
      | name          | price | stock |
      | m4 Other Fern | 5.00  | 10    |
    And "m4_buyer01" has bought 1 of "m4 Other Fern"
    And the client "m4_buyer02" is logged in to the Client App
    When My Purchases is opened
    Then My Purchases shows the message "You have not made any purchases yet."

  @G42-M4-UI-14
  Scenario: A guest is sent to the login page
    When My Purchases is opened
    Then the Client login page is shown

  @G42-M4-UI-15
  Scenario: The header of a logged-in client
    Given the client "m4_buyer01" is logged in to the Client App
    Then the header shows the user "m4_buyer01" with My Purchases and Logout
    And the header has no Login or Register link

  @bug @G42-M4-BUG-03
  Scenario: The purchase date is shown in Sri Lanka time
    Given these plants exist:
      | name          | price | stock |
      | m4 Clock Fern | 5.00  | 10    |
    And "m4_buyer01" has bought 1 of "m4 Clock Fern"
    And the client "m4_buyer01" is logged in to the Client App
    When My Purchases is opened
    Then the purchase date of "m4 Clock Fern" is shown in Sri Lanka time
