@api @regression
Feature: Booking management
  As a hotel booking client
  I want to create, find, change and cancel bookings
  So that reservations always reflect what the guest asked for

  Every scenario creates the booking it needs: the public API is shared and wiped periodically.

  Background:
    Given the client is authenticated

  @smoke
  Scenario: Create a booking
    When the client creates a booking with:
      | firstname       | Jane       |
      | lastname        | Doe        |
      | totalprice      | 150        |
      | depositpaid     | true       |
      | checkin         | 2027-06-01 |
      | checkout        | 2027-06-05 |
      | additionalneeds | Breakfast  |
    Then the response status is 200
    And the response matches the "created-booking-schema.json" schema
    And the created booking contains the submitted details

  Scenario: Retrieve a booking by id
    Given a booking exists
    When the client retrieves the booking
    Then the response status is 200
    And the response matches the "booking-schema.json" schema
    And the retrieved booking matches the created booking

  Scenario Outline: Find a booking by <filter>
    Given a booking exists
    When the client searches booking ids by "<filter>"
    Then the response status is 200
    And the results include the created booking

    Examples:
      | filter         |
      | name           |
      | check-in date  |
      | check-out date |

  Scenario: Replace a booking with PUT
    Given a booking exists
    When the client replaces the booking with new details
    Then the response status is 200
    And the response matches the "booking-schema.json" schema
    And the booking reflects the new details

  Scenario: Partially update a booking with PATCH
    Given a booking exists
    When the client updates the booking with:
      | firstname       | Updated       |
      | additionalneeds | Late checkout |
    Then the response status is 200
    And the booking reflects the new details

  Scenario: Cancel a booking
    Given a booking exists
    When the client deletes the booking
    Then the deletion is acknowledged
    And the booking can no longer be retrieved
