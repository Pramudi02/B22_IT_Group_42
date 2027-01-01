@m2 @ui
Feature: Admin Plant Management pages

  @G42-M2-UI-01
  Scenario: Search finds part of a plant name in any letter case
    Given these plants exist:
      | name          | price | stock |
      | m2 Rose Bush  | 5.00  | 10    |
      | m2 Tulip Bush | 5.00  | 10    |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "M2 ROSE" is searched in the Admin Plants list
    Then the Admin Plants list shows only:
      | m2 Rose Bush |

  @G42-M2-UI-02
  Scenario: Filtering by a main category shows the plants of its sub-categories
    Given the main category "m2Outdoor" with the sub-categories:
      | m2Palms |
      | m2Vines |
    And the main category "m2Indoor" with the sub-categories:
      | m2Moss |
    And these plants exist:
      | name        | category | price | stock |
      | m2 Fan Palm | m2Palms  | 5.00  | 10    |
      | m2 Ivy Vine | m2Vines  | 5.00  | 10    |
      | m2 Cup Moss | m2Moss   | 5.00  | 10    |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When all plants of the main category "m2Outdoor" are chosen in the Admin Plants list
    Then the Admin Plants list shows only:
      | m2 Fan Palm |
      | m2 Ivy Vine |

  @G42-M2-UI-03
  Scenario: Plants sort by price from high to low and format prices with 2 decimals
    Given these plants exist:
      | name      | price   | stock |
      | m2 Cheap  | 5.00    | 10    |
      | m2 Pricey | 1250.50 | 10    |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2" is searched in the Admin Plants list
    And the Admin Plants list is sorted by "price" "descending"
    Then the Admin Plants list shows in this order:
      | m2 Pricey |
      | m2 Cheap  |
    And the Admin Plants list shows price "1,250.50" for "m2 Pricey"

  @G42-M2-UI-04
  Scenario: Plants are sorted by name ascending by default
    Given these plants exist:
      | name     | price | stock |
      | m2 Beta  | 5.00  | 10    |
      | m2 Alpha | 5.00  | 10    |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2" is searched in the Admin Plants list
    Then the Admin Plants list shows in this order:
      | m2 Alpha |
      | m2 Beta  |

  @G42-M2-UI-05
  Scenario: Reset clears the search box and category filter
    Given the main category "m2Reset" with the sub-categories:
      | m2Sub |
    And these plants exist:
      | name      | category | price | stock |
      | m2 Fern A | m2Sub    | 5.00  | 10    |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Fern A" is searched in the Admin Plants list
    And all plants of the main category "m2Reset" are chosen in the Admin Plants list
    And the Admin Plants filters are reset
    Then the Admin Plants filters are cleared

  @G42-M2-UI-06
  Scenario: Searching for an unknown plant shows an empty message
    Given the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Ghost Lily" is searched in the Admin Plants list
    Then the Admin Plants list shows the empty message "No plants found"

  @G42-M2-UI-07
  Scenario: The Low badge is shown when stock is 4
    Given these plants exist:
      | name        | price | stock |
      | m2 Low Fern | 5.00  | 4     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Low Fern" is searched in the Admin Plants list
    Then the Admin Plants list shows the Low badge for "m2 Low Fern"

  @G42-M2-UI-08
  Scenario: The Low badge is hidden when stock is 6
    Given these plants exist:
      | name        | price | stock |
      | m2 Six Fern | 5.00  | 6     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Six Fern" is searched in the Admin Plants list
    Then the Admin Plants list does not show the Low badge for "m2 Six Fern"

  @G42-M2-UI-09 @bug @G42-M2-BUG-01
  Scenario: The Low badge should be hidden when stock is 5
    Given these plants exist:
      | name         | price | stock |
      | m2 Five Fern | 5.00  | 5     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Five Fern" is searched in the Admin Plants list
    Then the Admin Plants list does not show the Low badge for "m2 Five Fern"

  @G42-M2-UI-10 @bug @G42-M2-BUG-03
  Scenario: The Admin Plants list paginates at 10 rows per page
    Given 11 admin test plants named "m2 Page" exist
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Page" is searched in the Admin Plants list
    Then the Admin Plants list shows 10 rows
    When page 2 is selected in the Admin Plants list
    Then the Admin Plants list shows 1 row

  @G42-M2-UI-11
  Scenario: Admin can add a new plant from the Add Plant page
    Given the main category "m2Pots" with the sub-categories:
      | m2Clay |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "m2 Mint Pot", category "m2Clay", price "14.25" and quantity "8"
    Then the Admin Plants page opens with the alert "Plant created successfully"
    When "m2 Mint Pot" is searched in the Admin Plants list
    Then the Admin Plants list shows price "14.25" for "m2 Mint Pot"
    And the Admin Plants list shows quantity "8" for "m2 Mint Pot"

  Scenario Outline: The Add Plant form rejects invalid <case>
    Given the main category "m2Form" with the sub-categories:
      | m2Sub |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with raw name "<name>", category "<category>", price "<price>" and quantity "<quantity>"
    Then the Plant form error for "<field>" is "<message>"

    @G42-M2-UI-12
    Examples: Blank name
      | case       | name | category | price | quantity | field | message                |
      | blank name |      | m2Sub    | 5.00  | 1        | name  | Plant name is required |

    @G42-M2-UI-13
    Examples: Name shorter than 3 characters
      | case       | name | category | price | quantity | field | message                                        |
      | short name | ab   | m2Sub    | 5.00  | 1        | name  | Plant name must be between 3 and 25 characters |

    @G42-M2-UI-14
    Examples: Non-numeric price
      | case         | name     | category | price | quantity | field | message                |
      | text price   | m2 Text  | m2Sub    | abc   | 1        | price | Price must be a number |

    @G42-M2-UI-15
    Examples: Price with 3 decimal places
      | case        | name     | category | price  | quantity | field | message                                 |
      | 3 dec price | m2 Dec   | m2Sub    | 10.123 | 1        | price | Price can have at most 2 decimal places |

    @G42-M2-UI-16
    Examples: Price above the maximum
      | case        | name     | category | price    | quantity | field | message                     |
      | high price  | m2 High  | m2Sub    | 10000.01 | 1        | price | Price cannot exceed 10000.00 |

    @G42-M2-UI-17
    Examples: Negative quantity
      | case        | name     | category | price | quantity | field    | message                     |
      | neg qty     | m2 NegQ  | m2Sub    | 5.00  | -1       | quantity | Quantity cannot be negative |

    @G42-M2-UI-18
    Examples: Decimal quantity
      | case        | name     | category | price | quantity | field    | message                         |
      | dec qty     | m2 DecQ  | m2Sub    | 5.00  | 2.5      | quantity | Quantity must be a whole number |

    @G42-M2-UI-19
    Examples: Missing category
      | case        | name     | category | price | quantity | field      | message              |
      | no category | m2 NoCat |          | 5.00  | 1        | categoryId | Category is required |

  @G42-M2-UI-20 @bug @G42-M2-BUG-02
  Scenario: The Add Plant form should reject price 0
    Given the main category "m2ZeroU" with the sub-categories:
      | m2Sub |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "m2 Zero Form", category "m2Sub", price "0" and quantity "1"
    Then the Plant form error for "price" is "Price must be greater than 0"

  @G42-M2-UI-21
  Scenario: The Add Plant form shows a duplicate name error from the API
    Given the main category "m2DupU" with the sub-categories:
      | m2Succ |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Aloe | m2Succ   | 5.00  | 5     |
    And the admin is logged in to the Admin App
    And the Add Plant page is open
    When the Plant form is submitted with name "m2 ALOE", category "m2Succ", price "7.00" and quantity "2"
    Then the Plant form error for "name" is "Plant name already exists"

  @G42-M2-UI-22
  Scenario: Admin can edit an existing plant
    Given these plants exist:
      | name   | price | stock |
      | m2 Old | 5.00  | 10    |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Old" is searched in the Admin Plants list
    And Edit is clicked for "m2 Old" in the Admin Plants list
    And the Plant form is updated to name "m2 New", price "9.75" and quantity "2" and saved
    Then the Admin Plants page opens with the alert "Plant updated successfully"
    When "m2 New" is searched in the Admin Plants list
    Then the Admin Plants list shows price "9.75" for "m2 New"
    And the Admin Plants list shows quantity "2" for "m2 New"
    And the Admin Plants list shows the Low badge for "m2 New"

  @G42-M2-UI-23
  Scenario: Opening the Edit Plant page for a non-existent id shows not found
    Given the admin is logged in to the Admin App
    When the Edit Plant page for id 999999 is opened
    Then the Edit Plant page shows "Plant not found" with a Back to Plants link

  @G42-M2-UI-24
  Scenario: Admin can cancel deleting a plant
    Given these plants exist:
      | name    | price | stock |
      | m2 Keep | 5.00  | 5     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Keep" is searched in the Admin Plants list
    And deleting "m2 Keep" is started and cancelled in the Admin Plants list
    Then the Admin Plants list shows "m2 Keep"

  @G42-M2-UI-25
  Scenario: Admin can delete a plant without sales records
    Given these plants exist:
      | name    | price | stock |
      | m2 Drop | 5.00  | 5     |
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 Drop" is searched in the Admin Plants list
    And deleting "m2 Drop" is confirmed in the Admin Plants list
    Then the Admin Plants page shows the alert "Plant deleted successfully"
    And the Admin Plants list does not show "m2 Drop"

  @G42-M2-UI-26
  Scenario: Deleting a plant with sales records shows an error and keeps the plant
    Given these plants exist:
      | name        | price | stock |
      | m2 KeptSale | 5.00  | 5     |
    And a sale exists for "m2 KeptSale"
    And the admin is logged in to the Admin App
    And the Admin Plants page is open
    When "m2 KeptSale" is searched in the Admin Plants list
    And deleting "m2 KeptSale" is confirmed in the Admin Plants list
    Then the Admin Plants page shows the alert "Plant cannot be deleted because it has sales records."
    And the Admin Plants list shows "m2 KeptSale"
