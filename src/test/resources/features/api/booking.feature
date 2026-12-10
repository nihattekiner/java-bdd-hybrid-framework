@api @regression
Feature: Booking management
  As a hotel booking client
  I want to create, find, change and cancel bookings
  So that reservations always reflect what the guest asked for

  Every scenario creates the booking it needs: the public API is shared and wiped periodically.
  Input placeholders: [ax100] = "a" repeated 100 times.

  Background:
    Given the client is authenticated

  # ------------------------------------------------------------------ create

  @smoke @TC-API-020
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

  @TC-API-021
  Scenario: Create a booking without the optional additional needs
    When the client creates a booking without additional needs
    Then the response status is 200
    And the created booking contains the submitted details

  @TC-API-022
  Scenario Outline: Create a booking with <case>
    When the client creates a booking with first name "<first>", last name "<last>" and total price <price>
    Then the response status is 200
    And the created booking contains the submitted details

    Examples:
      | case                   | first   | last      | price  |
      | Turkish characters     | Çağla   | Şükrüoğlu | 120    |
      | a total price of zero  | Free    | Stay      | 0      |
      | a large total price    | Big     | Spender   | 999999 |
      | 100-character names    | [ax100] | [bx100]   | 200    |
      | an apostrophe          | D'Arcy  | O'Neil    | 80     |

  # ------------------------------------------------------------------ read

  @TC-API-023
  Scenario: Retrieve a booking by id
    Given a booking exists
    When the client retrieves the booking
    Then the response status is 200
    And the response matches the "booking-schema.json" schema
    And the retrieved booking matches the created booking

  @TC-API-024
  Scenario: Retrieve a booking as XML
    Given a booking exists
    When the client retrieves the booking as XML
    Then the response status is 200
    And the response is XML containing the booking's first name

  @TC-API-025
  Scenario: List all booking ids
    Given a booking exists
    When the client lists all booking ids
    Then the response status is 200
    And the response matches the "booking-ids-schema.json" schema
    And the results include the created booking

  @TC-API-026
  Scenario Outline: Find a booking by <filter>
    Given a booking exists
    When the client searches booking ids by "<filter>"
    Then the response status is 200
    And the results include the created booking

    Examples:
      | filter                       |
      | name                         |
      | first name                   |
      | last name                    |
      | check-in date                |
      | check-out date               |
      | check-in and check-out dates |

  @TC-API-027
  Scenario: Searching for a guest who has no booking returns an empty list
    When the client searches booking ids for a guest who does not exist
    Then the response status is 200
    And the results are empty

  # ------------------------------------------------------------------ update

  @TC-API-028
  Scenario: Replace a booking with PUT
    Given a booking exists
    When the client replaces the booking with new details
    Then the response status is 200
    And the response matches the "booking-schema.json" schema
    And the booking reflects the new details

  @TC-API-029
  Scenario: Replace a booking with PUT using Basic authentication instead of a token
    Given a booking exists
    When the client replaces the booking with new details using Basic authentication
    Then the response status is 200
    And the booking reflects the new details

  @TC-API-030
  Scenario: Partially update a booking with PATCH
    Given a booking exists
    When the client updates the booking with:
      | firstname       | Updated       |
      | additionalneeds | Late checkout |
    Then the response status is 200
    And the booking reflects the new details

  @TC-API-031
  Scenario Outline: Partially update only the <field>
    Given a booking exists
    When the client updates the booking with:
      | <field> | <value> |
    Then the response status is 200
    And the booking reflects the new details

    Examples:
      | field       | value   |
      | lastname    | Renamed |
      | totalprice  | 4321    |
      | depositpaid | true    |

  @TC-API-032
  Scenario: A PATCH with an empty body changes nothing
    Given a booking exists
    When the client sends an empty partial update
    Then the response status is 200
    And the booking reflects the new details

  # ------------------------------------------------------------------ delete

  @TC-API-033
  Scenario: Cancel a booking
    Given a booking exists
    When the client deletes the booking
    Then the deletion is acknowledged
    And the booking can no longer be retrieved
