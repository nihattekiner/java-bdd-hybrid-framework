@api
Feature: Authentication
  As an API consumer
  I want to exchange credentials for a token
  So that I can change bookings securely

  @smoke @regression @TC-API-010
  Scenario: Valid credentials return an access token
    When the client requests a token with valid credentials
    Then the response status is 200
    And the response matches the "auth-schema.json" schema
    And an access token is returned

  @regression @TC-API-011
  Scenario Outline: No token is issued for <case>
    When the client requests a token with username "<username>" and password "<password>"
    Then no access token is returned

    Examples:
      | case                      | username    | password    |
      | a wrong password          | admin       | wrong       |
      | an unknown username       | nobody      | password123 |
      | an empty username         |             | password123 |
      | an empty password         | admin       |             |
      | both fields empty         |             |             |
      | the username in uppercase | ADMIN       | password123 |
      | a single-character password | admin     | p           |
      | an SQL injection attempt  | ' OR '1'='1 | ' OR '1'='1 |

  @regression @TC-API-012
  Scenario: No token is issued for an empty request body
    When the client requests a token with an empty body
    Then no access token is returned

  @known-bug @BUG-API-001
  Scenario: Invalid credentials are rejected with 401 Unauthorized
    When the client requests a token with username "admin" and password "wrong-password"
    Then the response status is 401
    And no access token is returned
