@ui @regression
Feature: Cart and checkout
  As a customer with products in my cart
  I want to review my cart and pay for my order
  So that I receive the products I chose

  Background:
    Given the customer is signed in as "standard_user"

  Scenario: Cart lists the selected products with their prices
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
      | Sauce Labs Onesie   |
    When the customer opens the cart
    Then the cart contains:
      | product             | price  |
      | Sauce Labs Backpack | $29.99 |
      | Sauce Labs Onesie   | $7.99  |

  Scenario Outline: Checkout is blocked when the <missing> is missing
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer submits the checkout form with first name "<first>", last name "<last>" and postal code "<postal>"
    Then the checkout error "<error>" is shown

    Examples:
      | missing     | first | last | postal | error                          |
      | first name  |       | Doe  | 34000  | Error: First Name is required  |
      | last name   | Jane  |      | 34000  | Error: Last Name is required   |
      | postal code | Jane  | Doe  |        | Error: Postal Code is required |

  @smoke
  Scenario: Customer completes a purchase
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the customer proceeds to checkout
    When the customer submits valid checkout information
    Then the item total is "$39.98"
    And the order total equals the item total plus tax
    When the customer finishes the order
    Then the order confirmation "Thank you for your order!" is shown
    And the cart is empty
