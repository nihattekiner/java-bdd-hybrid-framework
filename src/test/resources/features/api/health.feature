@api
Feature: Service health
  As an API consumer
  I want a health endpoint
  So that I can tell whether the booking service is available before using it

  @smoke @regression @TC-API-001
  Scenario: Health check reports the service is up
    When the client checks the service health
    Then the service reports it is up
