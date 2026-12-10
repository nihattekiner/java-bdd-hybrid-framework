@ui @regression
Feature: Shopping cart
  As a customer with products in mind
  I want to review and adjust my cart
  So that I only pay for what I really want

  Background:
    Given the customer is signed in as "standard_user"

  @TC-UI-030
  Scenario: The cart lists the selected products with their prices
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
      | Sauce Labs Onesie   |
    When the customer opens the cart
    Then the cart contains:
      | product             | price  |
      | Sauce Labs Backpack | $29.99 |
      | Sauce Labs Onesie   | $7.99  |
    And every product in the cart has quantity 1

  @TC-UI-031
  Scenario: Removing a product on the cart page
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the customer opens the cart
    When the customer removes "Sauce Labs Backpack" from the cart
    Then the cart contains:
      | product               | price |
      | Sauce Labs Bike Light | $9.99 |
    And the cart badge shows 1

  @TC-UI-032
  Scenario: Removing every product leaves an empty cart
    Given the customer has added the following products to the cart:
      | Sauce Labs Onesie |
    And the customer opens the cart
    When the customer removes "Sauce Labs Onesie" from the cart
    Then the cart has no products
    And the cart is empty

  @TC-UI-033
  Scenario: Continue Shopping returns to the catalogue and keeps the cart
    Given the customer has added the following products to the cart:
      | Sauce Labs Bolt T-Shirt |
    And the customer opens the cart
    When the customer continues shopping
    Then the product catalogue is displayed
    And the cart badge shows 1

  @TC-UI-034
  Scenario: An empty cart shows no products
    When the customer opens the cart
    Then the cart has no products
