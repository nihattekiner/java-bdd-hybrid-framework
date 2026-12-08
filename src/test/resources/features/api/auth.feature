@api
Feature: Authentication
  As an API consumer
  I want to exchange credentials for a token
  So that I can change bookings securely

  @smoke @regression
  Scenario: Valid credentials return an access token
    When the client requests a token with valid credentials
    Then the response status is 200
    And the response matches the "auth-schema.json" schema
    And an access token is returned

  @known-bug @BUG-API-001
  Scenario: Invalid credentials are rejected with 401 Unauthorized
    When the client requests a token with username "admin" and password "wrong-password"
    Then the response status is 401
    And no access token is returned
