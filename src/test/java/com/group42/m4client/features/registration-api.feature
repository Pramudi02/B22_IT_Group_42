@m4 @api
Feature: Registration API

  @G42-M4-API-01
  Scenario: A valid registration is created
    Given the API is used without a token
    When registration is sent for username "m4_api01{id}" and email "m4api01{id}@test.com"
    Then the status code is 201
    And the response field "success" is "true"

  @G42-M4-API-02
  Scenario: An empty request body is rejected
    When registration is sent with an empty body
    Then the status code is 400
    And the response field "errors.fullName" is "Full name is required"

  @G42-M4-API-03
  Scenario: Only the first broken username rule is reported
    When registration is sent with:
      | fullName        | M4 Api Three         |
      | email           | m4api03{id}@test.com |
      | username        | ab!                  |
      | password        | M4Pass123            |
      | confirmPassword | M4Pass123            |
    Then the status code is 400
    And the response field "errors.username" is "Username must be between 4 and 20 characters"

  @G42-M4-API-04
  Scenario: A username in another letter case is a duplicate
    Given an account "m4_api04" is registered through the API
    When registration is sent for username "M4_API04{ID}" and email "m4other{id}@test.com"
    Then the status code is 409
    And the response field "errors.username" is "Username is already taken"

  @G42-M4-API-05
  Scenario: An email in another letter case is a duplicate
    Given an account "m4_api05" is registered through the API
    When registration is sent for username "m4_new{id}" and email "M4_API05{ID}@TEST.COM"
    Then the status code is 409
    And the response field "errors.email" is "Email is already registered"

  @G42-M4-API-06
  Scenario: The Admin username cannot be registered
    When registration is sent for username "admin" and email "m4api06{id}@test.com"
    Then the status code is 409
    And the response field "errors.username" is "Username is already taken"

  @G42-M4-API-07
  Scenario: An extra role field does not create an Admin
    When registration is sent with:
      | fullName        | M4 Api Seven         |
      | email           | m4api07{id}@test.com |
      | username        | m4_api07{id}         |
      | password        | M4Pass123            |
      | confirmPassword | M4Pass123            |
      | role            | ADMIN                |
    Then the status code is 201
    And the response field "data.role" is "CLIENT"

  @G42-M4-API-08
  Scenario: A different confirm password is rejected
    When registration is sent with:
      | fullName        | M4 Api Eight         |
      | email           | m4api08{id}@test.com |
      | username        | m4_api08{id}         |
      | password        | M4Pass123            |
      | confirmPassword | M4Pass124            |
    Then the status code is 400
    And the response field "errors.confirmPassword" is "Passwords do not match"

  @G42-M4-API-09
  Scenario: An email of 101 characters is rejected
    When registration is sent for username "m4_api09" with an email of 101 characters at "test.com"
    Then the status code is 400
    And the response field "errors.email" is "Email must not exceed 100 characters"

  @bug @G42-M4-BUG-01
  Scenario: An email of 100 characters is accepted
    When registration is sent for username "m4_mail" with an email of 100 characters at "t6.com"
    Then the status code is 201

  @bug @G42-M4-BUG-02
  Scenario: A client registered through the API can log in
    Given an account "m4_login" is registered through the API
    When the account "m4_login" logs in through the API
    Then the status code is 200
    And the response message is "Login successful"
