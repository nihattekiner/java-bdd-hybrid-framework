@ui @regression
Feature: Session and navigation
  As a signed-in customer
  I want to sign out, reset my state and move around with the menu
  So that my account and cart are under my control

  Background:
    Given the customer is signed in as "standard_user"

  @TC-UI-060
  Scenario: Signing out ends the session
    When the customer signs out
    Then the login page is displayed
    When the customer opens the product catalogue directly
    Then the login error "Epic sadface: You can only access '/inventory.html' when you are logged in." is shown

  @TC-UI-061
  Scenario: The browser Back button does not reopen the catalogue after signing out
    When the customer signs out
    And the customer goes back in the browser
    Then the login page is displayed

  @TC-UI-062
  Scenario: Resetting the app state empties the cart
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the customer resets the app state
    Then the cart is empty

  @TC-UI-063
  Scenario: "All Items" in the menu returns to the catalogue
    Given the customer opens the cart
    When the customer opens All Items from the menu
    Then the product catalogue is displayed

  @TC-UI-064
  Scenario: "About" in the menu points to the Sauce Labs website
    Then the About link points to "saucelabs.com"
