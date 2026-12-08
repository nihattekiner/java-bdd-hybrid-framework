@ui @regression
Feature: Product catalogue
  As a signed-in customer
  I want to sort products and manage my cart from the catalogue
  So that I can find and pick what I want quickly

  Background:
    Given the customer is signed in as "standard_user"

  Scenario Outline: Customer sorts the catalogue by <option>
    When the customer sorts products by "<option>"
    Then the products are sorted by <field> in <direction> order

    Examples:
      | option              | field | direction  |
      | Name (A to Z)       | name  | ascending  |
      | Name (Z to A)       | name  | descending |
      | Price (low to high) | price | ascending  |
      | Price (high to low) | price | descending |

  @smoke
  Scenario: Cart badge reflects the number of added products
    When the customer adds the following products to the cart:
      | Sauce Labs Backpack     |
      | Sauce Labs Bike Light   |
      | Sauce Labs Bolt T-Shirt |
    Then the cart badge shows 3

  Scenario: Removing a product from the catalogue updates the cart badge
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the customer removes "Sauce Labs Backpack" from the catalogue
    Then the cart badge shows 1
