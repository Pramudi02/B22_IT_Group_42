@m2 @api
Feature: Admin Plant Management API

  @G42-M2-API-01
  Scenario: The admin plants list returns 10 plants per page by default
    Given 11 admin test plants named "m2 Page" exist
    And the API is used with an admin token
    When the admin plants API is called without parameters
    Then the status code is 200
    And the admin plants API returns 10 plants
    And the response field "data.page" is "1"
    And the response field "data.size" is "10"

  @G42-M2-API-02
  Scenario: Search finds part of a plant name in any letter case
    Given these plants exist:
      | name          | price | stock |
      | m2 Lily White | 5.00  | 10    |
      | m2 Lily Red   | 5.00  | 10    |
      | m2 Iris Blue  | 5.00  | 10    |
    And the API is used with an admin token
    When the admin plants API is searched for "m2 LIL"
    Then the status code is 200
    And the admin plants API returns only:
      | m2 Lily White |
      | m2 Lily Red   |

  @G42-M2-API-03
  Scenario: Filtering by a main category returns the plants of its sub-categories
    Given the main category "m2Garden" with the sub-categories:
      | m2Roses |
      | m2Mints |
    And the main category "m2Other" with the sub-categories:
      | m2Ferns |
    And these plants exist:
      | name             | category | price | stock |
      | m2 Climb Rose    | m2Roses  | 5.00  | 10    |
      | m2 Spear Mint    | m2Mints  | 5.00  | 10    |
      | m2 Wood Fern     | m2Ferns  | 5.00  | 10    |
    And the API is used with an admin token
    When the admin plants API is called for the category "m2Garden"
    Then the status code is 200
    And the admin plants API returns only:
      | m2 Climb Rose |
      | m2 Spear Mint |

  Scenario Outline: The admin plants list rejects <parameter>=<value>
    Given the API is used with an admin token
    When the admin plants API is called with "<parameter>" set to "<value>"
    Then the status code is 400
    And the response message is "<message>"

    @G42-M2-API-04
    Examples: Sort field that is not allowed
      | parameter | value   | message                                           |
      | sortBy    | invalid | Invalid sortBy value. Allowed: name, price, quantity |

    @G42-M2-API-05
    Examples: Sort direction that is not allowed
      | parameter | value    | message                                |
      | sortDir   | sideways | Invalid sortDir value. Allowed: asc, desc |

    @G42-M2-API-06
    Examples: Page size above the limit
      | parameter | value | message                        |
      | size      | 101   | Size must be between 1 and 100 |

    @G42-M2-API-07
    Examples: Page number below 1
      | parameter | value | message                   |
      | page      | 0     | Page must be 1 or greater |

  Scenario Outline: The lowStock flag for stock <stock> is <lowStock>
    Given these plants exist:
      | name    | price | stock   |
      | <plant> | 5.00  | <stock> |
    And the API is used with an admin token
    When the plant "<plant>" is requested from the admin plants API
    Then the status code is 200
    And the response field "data.lowStock" is "<lowStock>"

    @G42-M2-API-08
    Examples: Highest stock that is low
      | plant        | stock | lowStock |
      | m2 Four Fern | 4     | true     |

    @G42-M2-API-09
    Examples: Lowest stock that is not low
      | plant        | stock | lowStock |
      | m2 Five Fern | 5     | false    |

  @G42-M2-API-10
  Scenario: Requesting a plant that does not exist returns 404
    Given the API is used with an admin token
    When the plant id 999999 is requested from the admin plants API
    Then the status code is 404
    And the response message is "Plant not found"

  @G42-M2-API-11
  Scenario: Admin can create a plant with valid details
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the API is used with an admin token
    When a plant "m2 Boston Fern" is created in "m2Ferns" with price "12.50" and quantity "10"
    Then the status code is 201
    And the response message is "Plant created successfully"
    And the admin plants API response has the category "m2Ferns" and parent "m2Indoor"
    And the response field "data.price" is "12.50"
    And the response field "data.quantity" is "10"
    And the response field "data.lowStock" is "false"

  @G42-M2-API-12
  Scenario: Creating a plant with a duplicate name in another letter case is rejected
    Given the main category "m2Flow" with the sub-categories:
      | m2Roses |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Rose | m2Roses  | 5.00  | 5     |
    And the API is used with an admin token
    When a plant "m2 ROSE" is created in "m2Roses" with price "6.00" and quantity "3"
    Then the status code is 409
    And the response field "errors.name" is "Plant name already exists"

  Scenario Outline: Creating a plant with invalid name "<name>" is rejected
    Given the main category "m2Name" with the sub-categories:
      | m2Sub |
    And the API is used with an admin token
    When a plant with raw name "<name>" is created in "m2Sub" with price "5.00" and quantity "1"
    Then the status code is 400
    And the response field "errors.name" is "<message>"

    @G42-M2-API-13
    Examples: Blank name
      | name | message                |
      |      | Plant name is required |

    @G42-M2-API-14
    Examples: Shorter than 3 characters
      | name | message                                        |
      | ab   | Plant name must be between 3 and 25 characters |

    @G42-M2-API-15
    Examples: Longer than 25 characters
      | name                       | message                                        |
      | abcdefghijklmnopqrstuvwxyz | Plant name must be between 3 and 25 characters |

  Scenario Outline: Creating a plant with a <length>-character name succeeds
    Given the main category "m2Edge" with the sub-categories:
      | m2Sub |
    And the API is used with an admin token
    When a plant with a <length>-character name is created in "m2Sub" with price "5.00" and quantity "1"
    Then the status code is 201
    And the admin plants API response has the created plant name

    @G42-M2-API-16
    Examples: Minimum valid length
      | length |
      | 3      |

    @G42-M2-API-17
    Examples: Maximum valid length
      | length |
      | 25     |

  @G42-M2-API-18
  Scenario: Creating a plant directly under a main category is rejected
    Given the main category "m2Main" with the sub-categories:
      | m2Sub |
    And the API is used with an admin token
    When a plant "m2 Bad Cat" is created in "m2Main" with price "5.00" and quantity "1"
    Then the status code is 400
    And the response field "errors.categoryId" is "Category must be a sub-category"

  @G42-M2-API-19
  Scenario: Creating a plant with a non-existent category is rejected
    Given the API is used with an admin token
    When a plant "m2 Ghost Cat" is created with category id 999999, price "5.00" and quantity "1"
    Then the status code is 400
    And the response field "errors.categoryId" is "Category not found"

  Scenario Outline: Creating a plant with price <price> and quantity <quantity> is rejected
    Given the main category "m2Val" with the sub-categories:
      | m2Sub |
    And the API is used with an admin token
    When a plant "<plant>" is created in "m2Sub" with price "<price>" and quantity "<quantity>"
    Then the status code is 400
    And the response field "<field>" is "<message>"

    @G42-M2-API-20
    Examples: Negative price
      | plant      | price | quantity | field        | message                      |
      | m2 Neg Prc | -1    | 1        | errors.price | Price must be greater than 0 |

    @G42-M2-API-21
    Examples: Price above the maximum
      | plant      | price    | quantity | field        | message                     |
      | m2 Max Prc | 10000.01 | 1        | errors.price | Price cannot exceed 10000.00 |

    @G42-M2-API-22
    Examples: Price with more than 2 decimal places
      | plant      | price  | quantity | field        | message                                 |
      | m2 Dec Prc | 10.123 | 1        | errors.price | Price can have at most 2 decimal places |

    @G42-M2-API-23
    Examples: Negative quantity
      | plant      | price | quantity | field           | message                     |
      | m2 Neg Qty | 5.00  | -1       | errors.quantity | Quantity cannot be negative |

    @G42-M2-API-24
    Examples: Decimal quantity
      | plant      | price | quantity | field           | message                         |
      | m2 Dec Qty | 5.00  | 2.5      | errors.quantity | Quantity must be a whole number |

  @G42-M2-API-25
  Scenario: Admin can update a plant while keeping its own name
    Given the main category "m2Upd" with the sub-categories:
      | m2Sub |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Jade | m2Sub    | 8.00  | 6     |
    And the API is used with an admin token
    When the plant "m2 Jade" is updated to name "m2 Jade" in "m2Sub" with price "15.50" and quantity "3"
    Then the status code is 200
    And the response message is "Plant updated successfully"
    And the response field "data.price" is "15.50"
    And the response field "data.quantity" is "3"
    And the response field "data.lowStock" is "true"

  @G42-M2-API-26
  Scenario: Updating a plant to another plant's name in another case is rejected
    Given the main category "m2Dup" with the sub-categories:
      | m2Sub |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Oak  | m2Sub    | 8.00  | 5     |
      | m2 Pine | m2Sub    | 9.00  | 5     |
    And the API is used with an admin token
    When the plant "m2 Oak" is updated to name "m2 PINE" in "m2Sub" with price "8.00" and quantity "5"
    Then the status code is 409
    And the response field "errors.name" is "Plant name already exists"

  @G42-M2-API-27
  Scenario: Updating a plant that does not exist returns 404
    Given the main category "m2Miss" with the sub-categories:
      | m2Sub |
    And the API is used with an admin token
    When the plant id 999999 is updated to name "m2 Ghost" in "m2Sub" with price "5.00" and quantity "1"
    Then the status code is 404
    And the response message is "Plant not found"

  @G42-M2-API-28
  Scenario: Admin can delete a plant that has no sales records
    Given these plants exist:
      | name          | price | stock |
      | m2 Trash Fern | 5.00  | 4     |
    And the API is used with an admin token
    When the plant "m2 Trash Fern" is deleted through the admin plants API
    Then the status code is 200
    And the response message is "Plant deleted successfully"
    When the plant "m2 Trash Fern" is requested from the admin plants API
    Then the status code is 404

  @G42-M2-API-29
  Scenario: Deleting a plant that has sales records is rejected
    Given these plants exist:
      | name         | price | stock |
      | m2 Sold Fern | 5.00  | 5     |
    And a sale exists for "m2 Sold Fern"
    And the API is used with an admin token
    When the plant "m2 Sold Fern" is deleted through the admin plants API
    Then the status code is 409
    And the response message is "Plant cannot be deleted because it has sales records."

  @G42-M2-API-30
  Scenario: Deleting a plant that does not exist returns 404
    Given the API is used with an admin token
    When the plant id 999999 is deleted through the admin plants API
    Then the status code is 404
    And the response message is "Plant not found"

  @G42-M2-API-31
  Scenario: The in-stock plants endpoint lists only plants with stock above 0
    Given these plants exist:
      | name       | price | stock |
      | m2 Stocked | 7.00  | 4     |
      | m2 Empty   | 7.00  | 0     |
    And the API is used with an admin token
    When the in-stock plants list is requested from the admin plants API
    Then the status code is 200
    And the admin plants in-stock list includes "m2 Stocked" with stock 4
    And the admin plants in-stock list does not include "m2 Empty"

  Scenario Outline: The admin plants API refuses <access>
    Given the API is used <access>
    When the admin plants API is called without parameters
    Then the status code is <status>
    And the response message is "<message>"

    @G42-M2-API-32
    Examples: Client account
      | access             | status | message                                            |
      | with a client token | 403    | You do not have permission to access this resource |

    @G42-M2-API-33
    Examples: Not logged in
      | access          | status | message                 |
      | without a token | 401    | Authentication required |

  @G42-M2-API-34 @bug @G42-M2-BUG-02
  Scenario: Creating a plant with price 0 should be rejected
    Given the main category "m2Zero" with the sub-categories:
      | m2Sub |
    And the API is used with an admin token
    When a plant "m2 Zero Cost" is created in "m2Sub" with price "0" and quantity "1"
    Then the status code is 400
    And the response field "errors.price" is "Price must be greater than 0"

  @G42-M2-API-35 @bug @G42-M2-BUG-02
  Scenario: Updating a plant with price 0 should be rejected
    Given the main category "m2ZUpd" with the sub-categories:
      | m2Sub |
    And these plants exist:
      | name       | category | price | stock |
      | m2 Priced  | m2Sub    | 5.00  | 4     |
    And the API is used with an admin token
    When the plant "m2 Priced" is updated to name "m2 Priced" in "m2Sub" with price "0" and quantity "4"
    Then the status code is 400
    And the response field "errors.price" is "Price must be greater than 0"

  @G42-M2-API-36 @bug @G42-M2-BUG-03
  Scenario: Page 2 of the admin plants API returns the remaining plant without skipping
    Given 11 admin test plants named "m2 Page" exist
    And the API is used with an admin token
    When the admin plants API is searched for "m2 Page" on page 2 with size 10
    Then the status code is 200
    And the admin plants API returns 1 plant

