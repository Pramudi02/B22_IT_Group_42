@m6 @ui
Feature: Plant Catalog page

  @G42-M6-UI-01
  Scenario: Search finds part of a name in any letter case
    Given these plants exist:
      | name          | price | stock |
      | m6 Rose Bush  | 5.00  | 10    |
      | m6 Tulip Bush | 5.00  | 10    |
    And the Plant Catalog is open
    When "M6 ROSE" is searched in the catalog
    Then the catalog lists only:
      | m6 Rose Bush |

  @G42-M6-UI-02
  Scenario: A main category shows the plants of its sub-categories
    Given the main category "m6Outdoor" with the sub-categories:
      | m6Palms |
      | m6Vines |
    And these plants exist:
      | name        | category | price | stock |
      | m6 Fan Palm | m6Palms  | 5.00  | 10    |
      | m6 Ivy Vine | m6Vines  | 5.00  | 10    |
    And the Plant Catalog is open
    When all plants of the main category "m6Outdoor" are chosen in the catalog
    Then the catalog lists only:
      | m6 Fan Palm |
      | m6 Ivy Vine |

  @G42-M6-UI-03
  Scenario: Plants are sorted by price from high to low
    Given these plants exist:
      | name           | price | stock |
      | m6 Cheap Fern  | 5.00  | 10    |
      | m6 Pricey Fern | 50.00 | 10    |
    And the Plant Catalog is open
    When "m6" is searched in the catalog
    And the catalog is sorted by "Price (high to low)"
    Then the catalog lists in this order:
      | m6 Pricey Fern |
      | m6 Cheap Fern  |

  @G42-M6-UI-09
  Scenario: Plants are sorted by name by default
    Given these plants exist:
      | name            | price | stock |
      | m6 Beta Orchid  | 5.00  | 10    |
      | m6 Alpha Orchid | 5.00  | 10    |
    And the Plant Catalog is open
    When "m6" is searched in the catalog
    Then the catalog lists in this order:
      | m6 Alpha Orchid |
      | m6 Beta Orchid  |

  Scenario Outline: The badge for stock <stock> is "<badge>"
    Given these plants exist:
      | name    | price | stock   |
      | <plant> | 5.00  | <stock> |
    And the Plant Catalog is open
    When "<plant>" is searched in the catalog
    Then the catalog badge of "<plant>" is "<badge>"

    @G42-M6-UI-05
    Examples: Low stock
      | plant       | stock | badge       |
      | m6 Low Fern | 3     | Only 3 left |

    @G42-M6-UI-06
    Examples: Lowest stock that is not low
      | plant            | stock | badge    |
      | m6 Barrel Cactus | 5     | In Stock |

    @bug @G42-M6-BUG-02
    Examples: Sold out
      | plant           | stock | badge        |
      | m6 Recheck Palm | 0     | Out of Stock |

  @G42-M6-UI-04 @bug @G42-M6-BUG-02
  Scenario: A sold out plant cannot be bought from the catalog
    Given these plants exist:
      | name             | price | stock |
      | m6 Golden Cactus | 5.00  | 0     |
    And the Plant Catalog is open
    When "m6 Golden Cactus" is searched in the catalog
    Then the catalog Buy button of "m6 Golden Cactus" is disabled

  @G42-M6-UI-07
  Scenario: Search for an unknown name
    Given the Plant Catalog is open
    When "m6 Ghost Lily" is searched in the catalog
    Then the catalog shows the message "No plants found"

  @G42-M6-UI-08
  Scenario: A plant name opens its details
    Given these plants exist:
      | name         | price | stock |
      | m6 Link Fern | 5.00  | 10    |
    And the Plant Catalog is open
    When "m6 Link Fern" is searched in the catalog
    And "m6 Link Fern" is clicked in the catalog
    Then the Plant Details page of "m6 Link Fern" opens
