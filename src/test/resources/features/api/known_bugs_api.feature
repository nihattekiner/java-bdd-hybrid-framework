@api @known-bug
Feature: Known defects in restful-booker
  restful-booker is a deliberately imperfect practice API. Each scenario below states the
  behaviour a standards-compliant REST API should have, so it fails while the defect exists.
  The tag @known-bug keeps them out of the default run; see docs/BUG_REPORTS.md for evidence.

  @BUG-API-002
  Scenario: Health check answers 200 OK
    When the client checks the service health
    Then the response status is 200

  @BUG-API-003
  Scenario: Deleting a booking answers 200 OK or 204 No Content
    Given the client is authenticated
    And a booking exists
    When the client deletes the booking
    Then the response status is 200 or 204

  @BUG-API-004
  Scenario: Deleting a booking that does not exist answers 404 Not Found
    Given the client is authenticated
    When the client deletes booking 999999999
    Then the response status is 404

  @BUG-API-005
  Scenario: Creating a booking without a first name answers 400 Bad Request
    When the client creates a booking without the "firstname" field
    Then the response status is 400

  @BUG-API-006
  Scenario: A booking with check-out before check-in is rejected
    When the client creates a booking with check-in "2027-03-10" and check-out "2027-03-05"
    Then the response status is 400

  @BUG-API-007
  Scenario: A booking with a negative total price is rejected
    When the client creates a booking with first name "Negative", last name "Price" and total price -100
    Then the response status is 400

  @BUG-API-008
  Scenario: A booking with an impossible calendar date is rejected
    When the client creates a booking with check-in "2027-13-45" and check-out "2027-14-50"
    Then the response status is 400

  @BUG-API-009
  Scenario: A booking with text as the total price is rejected
    When the client creates a booking with the text "abc" as total price
    Then the response status is 400
