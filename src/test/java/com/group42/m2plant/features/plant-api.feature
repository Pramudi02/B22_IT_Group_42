@m2 @api
Feature: Admin Plant Management API

  @G42-M2-API-01
  Scenario: Verify the plant list contains an existing plant
    Given these plants exist:
      | name   | price | stock |
      | m2 Ash | 12.50 | 8     |
    And the API is used with an admin token
    When the admin plants API is searched for "m2 Ash"
    Then the status code is 200
    And the admin plants API returns only:
      | m2 Ash |

  @G42-M2-API-02
  Scenario: Verify a plant is retrieved by ID
    Given these plants exist:
      | name       | price | stock |
      | m2 Oak     | 12.50 | 8     |
      | m2 Oak Red | 12.50 | 8     |
    And the API is used with an admin token
    When the plant "m2 Oak" is requested from the admin plants API
    Then the status code is 200
    And the admin plants API response has the plant name "m2 Oak"

  @G42-M2-API-03
  Scenario: Verify an unknown plant ID returns a lookup error
    Given the API is used with an admin token
    When the plant id 99999 is requested from the admin plants API
    Then the status code is 404
    And the response message is "Plant not found"

  @G42-M2-API-04
  Scenario: Verify creation with a decimal price
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the API is used with an admin token
    When a plant "m2 Cedar" is created in "m2Ferns" with price "12.50" and quantity "8"
    Then the status code is 201
    And the response field "data.price" is "12.50"

  @G42-M2-API-05
  Scenario: Verify creation with zero stock
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the API is used with an admin token
    When a plant "m2 Elm" is created in "m2Ferns" with price "12.50" and quantity "0"
    Then the status code is 201
    And the response field "data.quantity" is "0"

  Scenario Outline: Verify <case> is rejected
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the API is used with an admin token
    When a plant "<plant>" is created in "m2Ferns" with price "<price>" and quantity "<quantity>"
    Then the status code is 400
    And the response field "<field>" is "<message>"

    @G42-M2-API-06
    Examples: Negative price
      | case             | plant    | price | quantity | field        | message                      |
      | a negative price | m2 Beech | -0.01 | 8        | errors.price | Price must be greater than 0 |

    @G42-M2-API-07
    Examples: Null price
      | case         | plant    | price | quantity | field        | message           |
      | a null price | m2 Birch | null  | 8        | errors.price | Price is required |

    @G42-M2-API-08
    Examples: Negative stock
      | case           | plant    | price | quantity | field           | message                     |
      | negative stock | m2 Maple | 12.50 | -1       | errors.quantity | Quantity cannot be negative |

    @G42-M2-API-09
    Examples: Null quantity
      | case            | plant    | price | quantity | field           | message              |
      | a null quantity | m2 Basil | 12.50 | null     | errors.quantity | Quantity is required |

  @G42-M2-API-10
  Scenario: Verify the price can be updated
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Plum | m2Ferns  | 12.50 | 8     |
    And the API is used with an admin token
    When the plant "m2 Plum" is updated to name "m2 Plum" in "m2Ferns" with price "18.75" and quantity "8"
    Then the status code is 200
    And the response field "data.price" is "18.75"

  @G42-M2-API-11
  Scenario: Verify the quantity can be updated
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Pine | m2Ferns  | 12.50 | 8     |
    And the API is used with an admin token
    When the plant "m2 Pine" is updated to name "m2 Pine" in "m2Ferns" with price "12.50" and quantity "0"
    Then the status code is 200
    And the response field "data.quantity" is "0"

  @G42-M2-API-12
  Scenario: Verify an invalid stock update is rejected
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And these plants exist:
      | name    | category | price | stock |
      | m2 Moss | m2Ferns  | 12.50 | 8     |
    And the API is used with an admin token
    When the plant "m2 Moss" is updated to name "m2 Moss" in "m2Ferns" with price "12.50" and quantity "-1"
    Then the status code is 400
    And the response field "errors.quantity" is "Quantity cannot be negative"

  @G42-M2-API-13
  Scenario: Verify deletion removes an unused plant
    Given these plants exist:
      | name     | price | stock |
      | m2 Holly | 12.50 | 8     |
    And the API is used with an admin token
    When the plant "m2 Holly" is deleted through the admin plants API
    Then the status code is 200
    And the response message is "Plant deleted successfully"

  @G42-M2-API-14
  Scenario: Verify the plant list requires authentication
    Given the API is used without a token
    When the admin plants API is called without parameters
    Then the status code is 401
    And the response message is "Authentication required"

  @G42-M2-API-15
  Scenario: Verify a Client cannot read the Admin plant list
    Given the API is used with a client token
    When the admin plants API is called without parameters
    Then the status code is 403
    And the response message is "You do not have permission to access this resource"

  @bug @G42-M2-BUG-03
  Scenario: Creating a plant with price 0 through the API is rejected
    Given the main category "m2Indoor" with the sub-categories:
      | m2Ferns |
    And the API is used with an admin token
    When a plant "m2 Zero Fern" is created in "m2Ferns" with price "0" and quantity "8"
    Then the status code is 400
    And the response field "errors.price" is "Price must be greater than 0"
