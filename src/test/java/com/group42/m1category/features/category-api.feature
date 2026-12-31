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
