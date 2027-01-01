@m4 @ui
Feature: Registration page

  Scenario Outline: Registration is rejected for <field>
    Given the Registration page is open
    When the Registration form is submitted with:
      | Full Name        | <name>     |
      | Email            | <email>    |
      | Username         | <username> |
      | Password         | <password> |
      | Confirm Password | <confirm>  |
    Then the Registration page shows "<message>" below "<field>"

    @G42-M4-UI-01
    Examples: Empty full name
      | name | email                | username     | password  | confirm   | field     | message               |
      |      | m4user01{id}@test.com | m4_user01{id} | M4Pass123 | M4Pass123 | Full Name | Full name is required |

    @G42-M4-UI-02
    Examples: Email without a top-level domain
      | name        | email             | username      | password  | confirm   | field | message                            |
      | M4 User Two | m4user02@domain   | m4_user02{id} | M4Pass123 | M4Pass123 | Email | Please enter a valid email address |

    @G42-M4-UI-03
    Examples: Username with a hyphen
      | name          | email                 | username  | password  | confirm   | field    | message                                                  |
      | M4 User Three | m4user03{id}@test.com | m4-user03 | M4Pass123 | M4Pass123 | Username | Username can only contain letters, numbers and underscores |

    @G42-M4-UI-04
    Examples: Username of 3 characters
      | name         | email                 | username | password  | confirm   | field    | message                                    |
      | M4 User Four | m4user04{id}@test.com | m4u      | M4Pass123 | M4Pass123 | Username | Username must be between 4 and 20 characters |

    @G42-M4-UI-05
    Examples: Password without an uppercase letter
      | name         | email                 | username      | password  | confirm   | field    | message                                                                                   |
      | M4 User Five | m4user05{id}@test.com | m4_user05{id} | m4pass123 | m4pass123 | Password | Password must contain at least one uppercase letter, one lowercase letter and one number |

    @G42-M4-UI-06
    Examples: Different confirm password
      | name        | email                 | username      | password  | confirm   | field            | message                |
      | M4 User Six | m4user06{id}@test.com | m4_user06{id} | M4Pass123 | M4Pass124 | Confirm Password | Passwords do not match |

  @G42-M4-UI-07
  Scenario: A username in another letter case is taken
    Given the client account "m4_buyer01" already exists
    And the Registration page is open
    When the Registration form is submitted with:
      | Full Name        | M4 User Seven         |
      | Email            | m4user07{id}@test.com |
      | Username         | M4_BUYER01            |
      | Password         | M4Pass123             |
      | Confirm Password | M4Pass123             |
    Then the Registration page shows "Username is already taken" below "Username"

  @G42-M4-UI-08
  Scenario: A successful registration opens the login page
    Given the Registration page is open
    When a valid Registration form is submitted
    Then the page address is "/client/login"
    And the login page shows the message "Registration successful. Please log in."

  @G42-M4-UI-09
  Scenario: A logged-in client cannot open the Registration page
    Given the client "m4_buyer01" is logged in to the Client App
    When the Registration page address is visited
    Then the page address is "/client/plants"
