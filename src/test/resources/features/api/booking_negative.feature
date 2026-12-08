@api @regression
Feature: Booking access control and error handling
  As the owner of the booking service
  I want unauthenticated changes to be refused and unknown bookings to be reported
  So that guests' reservations cannot be altered by anyone else

  Background:
    Given the client is authenticated

  Scenario Outline: A <operation> request with <credentials> is refused
    Given a booking exists
    When the client sends a "<operation>" request for the booking with "<credentials>"
    Then the response status is 403
    And the booking is unchanged

    Examples:
      | operation | credentials      |
      | PUT       | no token         |
      | PATCH     | an invalid token |
      | DELETE    | no token         |

  Scenario: Requesting a booking that does not exist returns 404
    When the client retrieves booking 999999999
    Then the response status is 404
