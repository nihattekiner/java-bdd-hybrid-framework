@api @regression
Feature: Booking access control and error handling
  As the owner of the booking service
  I want unauthenticated changes to be refused and unknown bookings to be reported
  So that guests' reservations cannot be altered by anyone else

  Background:
    Given the client is authenticated

  @TC-API-040
  Scenario Outline: A <operation> request with <credentials> is refused
    Given a booking exists
    When the client sends a "<operation>" request for the booking with "<credentials>"
    Then the response status is 403
    And the booking is unchanged

    Examples:
      | operation | credentials      |
      | PUT       | no token         |
      | PUT       | an invalid token |
      | PATCH     | no token         |
      | PATCH     | an invalid token |
      | DELETE    | no token         |
      | DELETE    | an invalid token |

  @TC-API-041
  Scenario: Requesting a booking that does not exist returns 404
    When the client retrieves booking 999999999
    Then the response status is 404

  @TC-API-042
  Scenario: Requesting a booking with a non-numeric id returns 404
    When the client retrieves booking "abc"
    Then the response status is 404

  @TC-API-043
  Scenario: Deleting the same booking twice does not succeed the second time
    Given a booking exists
    And the client deletes the booking
    When the client deletes the booking
    Then the response status is not a success
