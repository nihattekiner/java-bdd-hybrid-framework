@ui @regression
Feature: Session management
  As a signed-in customer
  I want to sign out and reset my shopping state
  So that my account and cart are under my control

  Background:
    Given the customer is signed in as "standard_user"

  Scenario: Signing out ends the session
    When the customer signs out
    Then the login page is displayed
    When the customer opens the product catalogue directly
    Then the login error "Epic sadface: You can only access '/inventory.html' when you are logged in." is shown

  Scenario: Resetting the app state empties the cart
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the customer resets the app state
    Then the cart is empty
