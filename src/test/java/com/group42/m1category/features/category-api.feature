@m1 @api
Feature: Category Management API

  @G42-M1-API-01
  Scenario: Verify partial category name search is case-insensitive
    Given the API is used with an admin token
    And the M1 category data has no name containing "INDO"
    And the M1 main categories exist:
      | m1 Indoor |
      | m1 Garden |
    When the category list is searched for "INDO"
    Then the status code is 200
    And the category list contains only "m1 Indoor"

  @G42-M1-API-02
  Scenario: Verify the main category endpoint returns only main categories
    Given the API is used with an admin token
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    When the M1 main category list is requested
    Then the status code is 200
    And the M1 category response data includes "m1 Indoor"
    And every category in the M1 response data has no parent

  @G42-M1-API-03
  Scenario: Verify the sub-category endpoint returns only sub-categories
    Given the API is used with an admin token
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    When the M1 sub-category list is requested
    Then the status code is 200
    And the M1 category response data includes "m1 Cactus"
    And every category in the M1 response data has a parent

  @G42-M1-API-04
  Scenario: Verify an existing category can be retrieved by ID
    Given the API is used with an admin token
    And the M1 main category "m1 Aquatic" exists
    When the M1 category "m1 Aquatic" is requested by ID
    Then the status code is 200
    And the response field "data.name" is "m1 Aquatic"

  @G42-M1-API-05
  Scenario: Verify main category creation with a null parent ID
    Given the API is used with an admin token
    And the M1 category "m1 Blooms" does not exist
    When the M1 category "m1 Blooms" is created with a null parent ID
    Then the status code is 201
    And the response field "data.name" is "m1 Blooms"
    And the response field "data.parentId" is "null"

  @G42-M1-API-06
  Scenario: Verify sub-category creation with a valid parent ID
    Given the API is used with an admin token
    And the M1 main category "m1 Indoor" exists
    And the M1 category "m1 Cacti" does not exist
    When the M1 category "m1 Cacti" is created under parent "m1 Indoor"
    Then the status code is 201
    And the response field "data.name" is "m1 Cacti"
    And the M1 category response parentId matches "m1 Indoor"

  @G42-M1-API-11
  Scenario: Verify an existing main category name can be updated
    Given the API is used with an admin token
    And the M1 main category "m1 Shade" exists
    And the M1 category "m1 Shade2" does not exist
    When the M1 category "m1 Shade" is updated to "m1 Shade2" with a null parent ID
    Then the status code is 200
    And the response field "data.name" is "m1 Shade2"

  @G42-M1-API-12
  Scenario: Verify a category without sub-categories or plants can be deleted
    Given the API is used with an admin token
    And the M1 main category "m1 Vines" exists
    When the M1 category "m1 Vines" is deleted by ID
    Then the status code is 200
    And the response message is "Category deleted successfully"
