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

  @G42-M1-UI-05
  Scenario: Verify main category creation without a parent
    Given the admin is logged in to the Admin App
    And the M1 category "m1 Outdoor" does not exist
    When the M1 add category page is opened
    And the M1 category form is submitted with name "m1 Outdoor" and no parent
    Then the page address is "/admin/categories"
    And the M1 category page alert is "Category created successfully"
    When "m1 Outdoor" is searched on the M1 category list page
    Then the M1 category list page shows "m1 Outdoor" with parent "—"

  @G42-M1-UI-06
  Scenario: Verify sub-category creation with a valid parent
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Indoor" exists
    And the M1 category "m1 Moss" does not exist
    When the M1 add category page is opened
    And the M1 category form is submitted with name "m1 Moss" and parent "m1 Indoor"
    Then the page address is "/admin/categories"
    And the M1 category page alert is "Category created successfully"
    When the M1 category list page is filtered by parent "m1 Indoor"
    Then the M1 category list page shows "m1 Moss" with parent "m1 Indoor"

  @G42-M1-UI-07
  Scenario: Verify an empty category name is rejected
    Given the admin is logged in to the Admin App
    When the M1 add category page is opened
    And the M1 category form is submitted with name "" and no parent
    Then the M1 category name error is "Category name is required"

  @G42-M1-UI-08
  Scenario: Verify a category name shorter than 3 characters is rejected
    Given the admin is logged in to the Admin App
    When the M1 add category page is opened
    And the M1 category form is submitted with name "Al" and no parent
    Then the M1 category name error is "Category name must be between 3 and 10 characters"

  @G42-M1-UI-09
  Scenario: Verify a category name longer than 10 characters is rejected
    Given the admin is logged in to the Admin App
    When the M1 add category page is opened
    And the M1 category form is submitted with name "m1 Tropical" and no parent
    Then the M1 category name error is "Category name must be between 3 and 10 characters"

  @G42-M1-UI-10
  Scenario: Verify a case-insensitive duplicate main category name is rejected
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Cactus" exists
    When the M1 add category page is opened
    And the M1 category form is submitted with name "M1 CACTUS" and no parent
    Then the M1 category name error is "Category name already exists"

  @G42-M1-UI-11
  Scenario: Verify only main categories appear in the Parent Category dropdown
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    When the M1 add category page is opened
    Then the M1 parent dropdown lists only main categories including "m1 Indoor" and not "m1 Cactus"

  @G42-M1-UI-12
  Scenario: Verify an existing main category name can be updated
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Tropic" exists
    And the M1 category "m1 Foliage" does not exist
    When the M1 category list page is opened
    And Edit is clicked for "m1 Tropic" on the M1 category list page
    Then the M1 edit category page opens for "m1 Tropic"
    When the M1 category form is submitted with name "m1 Foliage" and no parent
    Then the page address is "/admin/categories"
    And the M1 category page alert is "Category updated successfully"
    When "m1 Foliage" is searched on the M1 category list page
    Then the M1 category list page shows "m1 Foliage" with parent "—"

  @G42-M1-UI-13
  Scenario: Verify cancelling category creation does not save the category
    Given the admin is logged in to the Admin App
    And the M1 category "m1 Bonsai" does not exist
    When the M1 add category page is opened
    And the M1 category form is cancelled after entering name "m1 Bonsai" and no parent
    Then the page address is "/admin/categories"
    When "m1 Bonsai" is searched on the M1 category list page
    Then the M1 category list page shows the empty message "No category found"

  @G42-M1-UI-14
  Scenario: Verify a category without sub-categories or plants can be deleted
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Herbs" exists
    When the M1 category list page is opened
    And "m1 Herbs" is deleted and confirmed on the M1 category list page
    Then the M1 category page alert is "Category deleted successfully"
    When "m1 Herbs" is searched on the M1 category list page
    Then the M1 category list page shows the empty message "No category found"

  @G42-M1-UI-15
  Scenario: Verify deletion of a main category with sub-categories is blocked
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Outdoor" exists with sub-category "m1 Shrubs"
    When the M1 category list page is opened
    And "m1 Outdoor" is deleted and confirmed on the M1 category list page
    Then the M1 category page alert is "Category cannot be deleted because it has 1 sub-category."
    And the M1 category list page shows "m1 Outdoor" with parent "—"

  @bug @G42-M1-BUG-01
  Scenario: Reset clears the search box and allows subsequent parent filtering
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    And the M1 main category "m1 Garden" exists with sub-category "m1 Roses"
    When the M1 category list page is opened
    And "m1 Cactus" is searched on the M1 category list page
    Then the M1 category list page shows only "m1 Cactus"
    When Reset is clicked on the M1 category list page
    Then the M1 category list page resets cleanly and parent filter "m1 Garden" shows "m1 Roses"

  @bug @G42-M1-BUG-02
  Scenario: Invalid size parameter in the category list URL falls back to default page size
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    And the M1 main category "m1 Garden" exists with sub-category "m1 Roses"
    When the M1 category list page is opened with query "size=101"
    Then the M1 category list page loads the 4 test categories without an error alert

  @bug @G42-M1-BUG-03
  Scenario: Admin top navigation bar displays the correctly spelled application name
    Given the admin is logged in to the Admin App
    And the M1 main category "m1 Indoor" exists with sub-category "m1 Cactus"
    And the M1 main category "m1 Garden" exists with sub-category "m1 Roses"
    Then the M1 admin top bar displays "QA Training App · Admin" across category pages on desktop and mobile viewports for "m1 Indoor"
