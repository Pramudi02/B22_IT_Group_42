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

  @G42-M1-API-07
  Scenario: Verify category creation with an empty name is rejected
    Given the API is used with an admin token
    When the M1 category "" is created with a null parent ID
    Then the status code is 400
    And the response field "errors.name" is "Category name is required"

  @G42-M1-API-08
  Scenario: Verify a category name shorter than 3 characters is rejected
    Given the API is used with an admin token
    When the M1 category "Al" is created with a null parent ID
    Then the status code is 400
    And the response field "errors.name" is "Category name must be between 3 and 10 characters"

  @G42-M1-API-09
  Scenario: Verify a case-insensitive duplicate main category name is rejected
    Given the API is used with an admin token
    And the M1 main category "m1 Herbs" exists
    When the M1 category "M1 HERBS" is created with a null parent ID
    Then the status code is 409
    And the response field "errors.name" is "Category name already exists"

  @G42-M1-API-10
  Scenario: Verify using a sub-category as a parent is rejected
    Given the API is used with an admin token
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    And the M1 category "m1 Moss" does not exist
    When the M1 category "m1 Moss" is created under parent "m1 Cactus"
    Then the status code is 400
    And the response field "errors.parentId" is "Parent category must be a main category"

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

  @G42-M1-API-13
  Scenario: Verify deletion of a main category with sub-categories is blocked
    Given the API is used with an admin token
    And the M1 main category "m1 Outdoor" exists with sub-category "m1 Shrubs"
    When the M1 category "m1 Outdoor" is deleted by ID
    Then the status code is 409
    And the response message is "Category cannot be deleted because it has 1 sub-category."
    And the M1 category "m1 Outdoor" still exists

  @G42-M1-API-14
  Scenario: Verify category list access without a token is rejected
    Given the API is used without a token
    When the M1 category list is requested
    Then the status code is 401
    And the response message is "Authentication required"

  @G42-M1-API-15
  Scenario: Verify category list access with a Client token is rejected
    Given the API is used with a client token
    When the M1 category list is requested
    Then the status code is 403
    And the response message is "You do not have permission to access this resource"
