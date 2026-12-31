@m3 @api
Feature: Sales API

  Scenario Outline: Reading the sales list <access> is refused
    Given the API is used <access>
    When the sales API list is requested
    Then the status code is <status>
    And the response message is "<message>"

    @G42-M3-API-14
    Examples: Not logged in
      | access          | status | message                 |
      | without a token | 401    | Authentication required |

    @G42-M3-API-15
    Examples: Client account
      | access              | status | message                                           |
      | with a client token | 403    | You do not have permission to access this resource |
