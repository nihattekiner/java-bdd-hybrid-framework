@ui @regression
Feature: Product catalogue
  As a signed-in customer
  I want to browse, sort and pick products
  So that I can find what I want quickly

  Background:
    Given the customer is signed in as "standard_user"

  @TC-UI-010
  Scenario: The catalogue lists six products, each with a name, a price and an image
    Then the catalogue shows 6 products
    And every product has a name, a price and an image

  @TC-UI-011
  Scenario: The catalogue is sorted by name from A to Z by default
    Then the selected sort option is "Name (A to Z)"
    And the products are sorted by name in ascending order

  @TC-UI-012
  Scenario Outline: Customer sorts the catalogue by <option>
    When the customer sorts products by "<option>"
    Then the products are sorted by <field> in <direction> order
    And the selected sort option is "<option>"

    Examples:
      | option              | field | direction  |
      | Name (A to Z)       | name  | ascending  |
      | Name (Z to A)       | name  | descending |
      | Price (low to high) | price | ascending  |
      | Price (high to low) | price | descending |

  @smoke @TC-UI-013
  Scenario: Cart badge reflects the number of added products
    When the customer adds the following products to the cart:
      | Sauce Labs Backpack     |
      | Sauce Labs Bike Light   |
      | Sauce Labs Bolt T-Shirt |
    Then the cart badge shows 3

  @TC-UI-014
  Scenario: Removing a product from the catalogue updates the cart badge
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the customer removes "Sauce Labs Backpack" from the catalogue
    Then the cart badge shows 1

  @TC-UI-015
  Scenario: Adding every product shows six on the cart badge
    When the customer adds all products to the cart
    Then the cart badge shows 6

  @TC-UI-016
  Scenario: Removing the only product hides the cart badge
    Given the customer has added the following products to the cart:
      | Sauce Labs Onesie |
    When the customer removes "Sauce Labs Onesie" from the catalogue
    Then the cart is empty

  @TC-UI-017
  Scenario: The product button switches between "Add to cart" and "Remove"
    Then the button of "Sauce Labs Backpack" reads "Add to cart"
    When the customer adds the following products to the cart:
      | Sauce Labs Backpack |
    Then the button of "Sauce Labs Backpack" reads "Remove"
    When the customer removes "Sauce Labs Backpack" from the catalogue
    Then the button of "Sauce Labs Backpack" reads "Add to cart"

  @TC-UI-018
  Scenario: The product details page shows the same name and price as the catalogue
    When the customer opens the product "Sauce Labs Fleece Jacket"
    Then the product details show "Sauce Labs Fleece Jacket" priced at "$49.99"

  @TC-UI-019
  Scenario: A product can be added to the cart from its details page
    When the customer opens the product "Sauce Labs Bike Light"
    And the customer adds the product to the cart from its details page
    Then the cart badge shows 1
    When the customer goes back to the products
    Then the product catalogue is displayed
    And the button of "Sauce Labs Bike Light" reads "Remove"

  @TC-UI-020
  Scenario: The cart survives a page refresh
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the customer refreshes the page
    Then the cart badge shows 2
