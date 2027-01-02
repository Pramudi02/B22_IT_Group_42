@m4 @ui
Feature: Plant Details page

  @G42-M4-UI-10
  Scenario: The category is shown with its parent
    Given the main category "m4Indoor" with the sub-categories:
      | m4Ferns |
    And these plants exist:
      | name          | category | price | stock |
      | m4 Fern Plant | m4Ferns  | 12.50 | 10    |
    When the details of "m4 Fern Plant" are opened
    Then the Plant Details page shows the category "m4Ferns" under "m4Indoor"

  @G42-M4-UI-11
  Scenario: An unknown plant id is not found
    When the details of plant id 99999 are opened
    Then the Plant Details page says "Plant not found"
