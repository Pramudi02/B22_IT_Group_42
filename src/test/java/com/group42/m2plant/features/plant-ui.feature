@m2 @ui
Feature: Admin Plant Management pages

  Scenario Outline: Verify the Low badge for <plant> with <stock> units
    Given these plants exist:
      | name    | price | stock   |
      | <plant> | 12.50 | <stock> |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "<plant>" is searched in the Admin Plants list
    Then the Admin Plants list <badge> the Low badge for "<plant>"

    @G42-M2-UI-01
    Examples: Out of stock
      | plant        | stock | badge         |
      | m2 Zero Fern | 0     | shows         |

    @G42-M2-UI-02
    Examples: Highest low-stock quantity
      | plant        | stock | badge         |
      | m2 Four Fern | 4     | shows         |

    @G42-M2-UI-03 @bug @G42-M2-BUG-01
    Examples: First quantity above the low-stock range
      | plant        | stock | badge         |
      | m2 Five Fern | 5     | does not show |

  @G42-M2-UI-04
  Scenario: Verify a plant can be added
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "m2 Aloe", category "m2Ferns", price "12.50" and quantity "8"
    Then the Admin Plants page opens with the alert "Plant created successfully"

  @G42-M2-UI-05
  Scenario: Verify zero stock can be saved
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "m2 Palm", category "m2Ferns", price "12.50" and quantity "0"
    Then the Admin Plants page opens with the alert "Plant created successfully"
    When "m2 Palm" is searched in the Admin Plants list
    Then the Admin Plants list shows quantity "0" for "m2 Palm"

  Scenario Outline: Verify <case> is rejected
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "<plant>", category "m2Ferns", price "<price>" and quantity "<quantity>"
    Then the Plant form error for "<field>" is "<message>"

    @G42-M2-UI-06
    Examples: Negative price
      | case             | plant   | price | quantity | field | message                      |
      | a negative price | m2 Iris | -0.01 | 8        | price | Price must be greater than 0 |

    @G42-M2-UI-07
    Examples: Blank price
      | case          | plant   | price | quantity | field | message           |
      | a blank price | m2 Lily |       | 8        | price | Price is required |

    @G42-M2-UI-08
    Examples: Negative stock
      | case           | plant   | price | quantity | field    | message                     |
      | negative stock | m2 Rose | 12.50 | -1       | quantity | Quantity cannot be negative |

    @G42-M2-UI-09
    Examples: Fractional stock
      | case             | plant   | price | quantity | field    | message                         |
      | fractional stock | m2 Sage | 12.50 | 1.5      | quantity | Quantity must be a whole number |

    @G42-M2-UI-10
    Examples: Blank quantity
      | case             | plant   | price | quantity | field    | message              |
      | a blank quantity | m2 Mint | 12.50 |          | quantity | Quantity is required |

  @G42-M2-UI-11
  Scenario: Verify editing the price saves the new value
    Given these plants exist:
      | name   | price | stock |
      | m2 Ivy | 10.00 | 8     |
    And the admin is logged in to the Admin App
    And the Edit Plant page of "m2 Ivy" is open
    When only the price is changed to "14.50" on the Edit Plant page and saved
    Then the Admin Plants page opens with the alert "Plant updated successfully"
    When "m2 Ivy" is searched in the Admin Plants list
    Then the Admin Plants list shows price "14.50" for "m2 Ivy"

  @G42-M2-UI-12 @bug @G42-M2-BUG-01
  Scenario: Verify that increasing stock from four to five units removes the Low badge
    Given these plants exist:
      | name      | price | stock |
      | m2 Bamboo | 12.50 | 4     |
    And the admin is logged in to the Admin App
    And the Edit Plant page of "m2 Bamboo" is open
    When only the quantity is changed to "5" on the Edit Plant page and saved
    Then the Admin Plants page opens with the alert "Plant updated successfully"
    When "m2 Bamboo" is searched in the Admin Plants list
    Then the Admin Plants list shows quantity "5" for "m2 Bamboo"
    And the Admin Plants list does not show the Low badge for "m2 Bamboo"

  @G42-M2-UI-13
  Scenario: Verify editing the name saves the new value
    Given these plants exist:
      | name     | price | stock |
      | m2 Daisy | 12.50 | 8     |
    And the admin is logged in to the Admin App
    And the Edit Plant page of "m2 Daisy" is open
    When only the name is changed to "m2 Daisy Red" on the Edit Plant page and saved
    Then the Admin Plants page opens with the alert "Plant updated successfully"
    When "m2 Daisy" is searched in the Admin Plants list
    Then the Admin Plants list shows only:
      | m2 Daisy Red |

  @G42-M2-UI-14
  Scenario: Verify the edit form loads the selected plant
    Given these plants exist:
      | name        | price | stock |
      | m2 Jade     | 12.50 | 8     |
      | m2 Jade Red | 12.50 | 8     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Jade" is searched in the Admin Plants list
    And Edit is clicked for "m2 Jade Red" in the Admin Plants list
    Then the Plant form shows the name "m2 Jade Red"

  @G42-M2-UI-15
  Scenario: Verify an unused plant can be deleted
    Given these plants exist:
      | name     | price | stock |
      | m2 Thyme | 12.50 | 8     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Thyme" is searched in the Admin Plants list
    And deleting "m2 Thyme" is confirmed in the Admin Plants list
    Then the Admin Plants page shows the alert "Plant deleted successfully"

  @bug @G42-M2-BUG-02
  Scenario: Browser Back restores the previous Plants search
    Given these plants exist:
      | name         | price | stock |
      | m2 Fern Five | 12.50 | 5     |
      | m2 Fern Four | 12.50 | 4     |
      | m2 Scale     | 12.50 | 8     |
    And the admin is logged in to the Admin App
    And the Edit Plant page of "m2 Scale" is open
    And the Admin Plants page is open
    When "m2 Fern Five" is searched in the Admin Plants list
    And "m2 Fern Four" is searched in the Admin Plants list
    And the browser Back button is pressed on the Admin Plants list
    Then the Admin Plants search box shows "m2 Fern Five"
    And the Admin Plants list shows only:
      | m2 Fern Five |

  @bug @G42-M2-BUG-03
  Scenario: The Add Plant form rejects price 0
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "m2 Zero Fern", category "m2Ferns", price "0" and quantity "8"
    Then the Plant form error for "price" is "Price must be greater than 0"
