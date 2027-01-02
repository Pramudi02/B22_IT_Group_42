@m5 @ui
Feature: Users page

  @G42-M5-UI-01
  Scenario: A Guest is redirected to the Admin login page
    When the users page is opened from the address bar
    Then the page address is "/admin/login"
    And the user list is not shown on the page

  @G42-M5-UI-02
  Scenario: Admin accounts are not listed
    Given the admin is logged in to the Admin App
    When the users page is opened from the address bar
    And the user list pages are all read with the Next button
    Then the user list pages include "user"
    And the user list pages do not include "admin"

  @G42-M5-UI-03
  Scenario: The row of an Active user shows the details and only Deactivate
    Given the M5 clients are registered:
      | username    | full name       | email               |
      | m5_client03 | M5 Client Three | m5client03@test.com |
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    When the users page is searched for "m5_client03"
    Then the user list row of "m5_client03" has the full name "M5 Client Three" and the email "m5client03@test.com"
    And the user list row of "m5_client03" has today's Sri Lanka date as the registered date
    And the user list row of "m5_client03" has a green "Active" badge
    And the user list row of "m5_client03" has only the action "Deactivate"

  @G42-M5-UI-04
  Scenario: The row of an Inactive user shows a grey badge and only Activate
    Given the M5 clients are registered:
      | username    | full name      | email               |
      | m5_client04 | M5 Client Four | m5client04@test.com |
    And the M5 client "m5_client04" is deactivated
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    When the users page is searched for "m5_client04"
    Then the user list row of "m5_client04" has a grey "Inactive" badge
    And the user list row of "m5_client04" has only the action "Activate"

  @G42-M5-UI-05
  Scenario: Search finds part of an email in any letter case
    Given the M5 clients are registered:
      | username   | full name     | email              |
      | m5_mail05  | M5 Mail Five  | m5find05@test.com  |
      | m5_other05 | M5 Other Five | m5other05@test.com |
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    When the users page is searched in capital letters for "m5find05@test" without the "m5"
    Then the user list on the page shows only:
      | m5_mail05 |

  @G42-M5-UI-06
  Scenario: The Inactive status filter lists only Inactive users
    Given the M5 clients are registered:
      | username   | full name       | email              |
      | m5_inact06 | M5 Inactive Six | m5inact06@test.com |
      | m5_act06   | M5 Active Six   | m5act06@test.com   |
    And the M5 client "m5_inact06" is deactivated
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    When the users page status filter is changed to "Inactive"
    Then the user list on the page includes "m5_inact06"
    And the user list on the page does not include "m5_act06"
    And the user list on the page has a grey "Inactive" badge in every row

  @G42-M5-UI-07
  Scenario: A search without a match shows "No users found"
    Given the admin is logged in to the Admin App
    And the users page is opened from the address bar
    When the users page is searched for "m5nomatch07"
    Then the users page shows the message "No users found"
    And the user list on the page has no users
    And the users page summary line is empty

  @G42-M5-UI-08
  Scenario: A user is deactivated after the prompt is confirmed
    Given the M5 clients are registered:
      | username    | full name       | email               |
      | m5_client08 | M5 Client Eight | m5client08@test.com |
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    And the users page is searched for "m5_client08"
    When the user list button Deactivate of "m5_client08" is clicked
    Then the users page dialog has the title "Deactivate user"
    And the users page dialog for "m5_client08" has the text "Are you sure you want to deactivate m5_client08?"
    And the users page dialog has the buttons:
      | Cancel     |
      | Deactivate |
    When the users page dialog button Deactivate is clicked
    Then the users page shows the alert "User deactivated successfully."
    And the user list row of "m5_client08" has a grey "Inactive" badge

  @G42-M5-UI-09 @bug @G42-M5-BUG-01
  Scenario: Cancelling the prompt does not deactivate the user
    Given the M5 clients are registered:
      | username    | full name      | email               |
      | m5_client09 | M5 Client Nine | m5client09@test.com |
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    And the users page is searched for "m5_client09"
    When the user list button Deactivate of "m5_client09" is clicked
    And the users page dialog button Cancel is clicked
    Then the users page shows no alert
    When the users page is reloaded
    And the users page is searched for "m5_client09"
    Then the user list row of "m5_client09" has a green "Active" badge
    And the user list row of "m5_client09" has only the action "Deactivate"
    And the M5 client "m5_client09" still has the status "ACTIVE"

  @G42-M5-UI-10
  Scenario: A user is activated without a prompt
    Given the M5 clients are registered:
      | username    | full name     | email               |
      | m5_client10 | M5 Client Ten | m5client10@test.com |
    And the M5 client "m5_client10" is deactivated
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    And the users page is searched for "m5_client10"
    When the user list button Activate of "m5_client10" is clicked
    Then the users page shows the alert "User activated successfully."
    And the users page shows no dialog
    And the user list row of "m5_client10" has a green "Active" badge

  @G42-M5-UI-11
  Scenario: An open Client session ends after the deactivation
    Given the M5 clients are registered:
      | username    | full name        | email               |
      | m5_client11 | M5 Client Eleven | m5client11@test.com |
    And the M5 client "m5_client11" is logged in to the Client App in a second browser context
    And the M5 client page My Purchases is open
    And the admin is logged in to the Admin App
    And the users page is opened from the address bar
    And the users page is searched for "m5_client11"
    When the user list button Deactivate of "m5_client11" is clicked
    And the users page dialog button Deactivate is clicked
    Then the users page shows the alert "User deactivated successfully."
    When the M5 client page is reloaded
    Then the M5 client page has the address "/client/login"
    And the M5 client page shows the message "Your account is inactive. Please contact support."
