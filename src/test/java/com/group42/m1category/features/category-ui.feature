@m1 @ui
Feature: Category Management UI

  @G42-M1-UI-01
  Scenario: Verify partial category name search is case-insensitive
    Given the admin is logged in to the Admin App
    And the M1 category data has no name containing "INDO"
    And the M1 main categories exist:
      | m1 Indoor |
      | m1 Garden |
    When the M1 category list page is opened
    And "INDO" is searched on the M1 category list page
    Then the M1 category list page shows only "m1 Indoor"

  @G42-M1-UI-02
  Scenario: Verify categories can be filtered by parent category
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    And the M1 main category "m1 Garden" exists with sub-category "m1 Roses"
    When the M1 category list page is opened
    And the M1 category list page is filtered by parent "m1 Indoor"
    Then the M1 category list page shows only sub-categories of "m1 Indoor" including "m1 Cactus"

  @G42-M1-UI-03
  Scenario: Verify categories are sorted by name in descending order
    Given the admin is logged in to the Admin App
    And the M1 main categories exist:
      | m1 Aloe  |
      | m1 Palms |
    When the M1 category list page is opened
    And the M1 category list page is sorted by Name descending
    Then the M1 category list page names are in descending alphabetical order including "m1 Palms" before "m1 Aloe"

  @G42-M1-UI-04
  Scenario: Verify no-match category search displays an empty result message
    Given the admin is logged in to the Admin App
    And the M1 category data has no name containing "Orchids"
    When the M1 category list page is opened
    And "Orchids" is searched on the M1 category list page
    Then the M1 category list page shows the empty message "No category found"
