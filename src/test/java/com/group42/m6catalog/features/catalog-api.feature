@m6 @api
Feature: Plant Catalog API

  @G42-M6-API-01
  Scenario: The catalog returns 12 plants per page by default
    Given 13 plants named "m6 Page" exist
    When the catalog API is called without parameters
    Then the status code is 200
    And the catalog API returns 12 plants

  @G42-M6-API-02
  Scenario: Search finds part of a name in any letter case
    Given these plants exist:
      | name          | price | stock |
      | m6 Lily White | 5.00  | 10    |
      | m6 Lily Red   | 5.00  | 10    |
      | m6 Iris Blue  | 5.00  | 10    |
    When the catalog API is searched for "m6 LIL"
    Then the status code is 200
    And the catalog API returns only:
      | m6 Lily White |
      | m6 Lily Red   |

  @G42-M6-API-03
  Scenario: A main category returns the plants of its sub-categories
    Given the main category "m6Garden" with the sub-categories:
      | m6Roses |
      | m6Mints |
    And these plants exist:
      | name             | category | price | stock |
      | m6 Climbing Rose | m6Roses  | 5.00  | 10    |
      | m6 Spear Mint    | m6Mints  | 5.00  | 10    |
    When the catalog API is called for the category "m6Garden"
    Then the status code is 200
    And the catalog API returns only:
      | m6 Climbing Rose |
      | m6 Spear Mint    |

  Scenario Outline: The catalog rejects <parameter>=<value>
    When the catalog API is called with "<parameter>" set to "<value>"
    Then the status code is 400
    And the response message is "<message>"

    @G42-M6-API-04
    Examples: Sort field that is not allowed
      | parameter | value    | message                                     |
      | sortBy    | quantity | Invalid sortBy value. Allowed: name, price  |

    @G42-M6-API-14
    Examples: Page size above the limit
      | parameter | value | message                        |
      | size      | 101   | Size must be between 1 and 100 |

  Scenario Outline: The available quantity for stock <stock> is <quantity>
    Given these plants exist:
      | name    | price | stock   |
      | <plant> | 5.00  | <stock> |
    When the catalog API is searched for "<search>"
    Then the status code is 200
    And the catalog API returns the available quantity <quantity>

    @G42-M6-API-05
    Examples: Hidden when the stock is 5 or more
      | plant         | stock | search   | quantity |
      | m6 Seven Fern | 7     | m6 Seven | null     |

    @G42-M6-API-06
    Examples: Exact when the stock is 1 to 4
      | plant       | stock | search | quantity |
      | m6 Two Fern | 2     | m6 Two | 2        |

  @G42-M6-API-07
  Scenario: The category list includes sub-categories
    Given the main category "m6Pots" with the sub-categories:
      | m6Clay |
    When the catalog category list is requested
    Then the status code is 200
    And the category "m6Pots" is returned with the sub-category "m6Clay"
