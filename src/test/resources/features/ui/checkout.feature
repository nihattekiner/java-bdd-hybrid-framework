@ui @regression
Feature: Checkout
  As a customer with products in my cart
  I want to enter my details and pay
  So that I receive the products I chose

  Input placeholders: [space] = one space character, [ax50] = "a" repeated 50 times.

  Background:
    Given the customer is signed in as "standard_user"

  @TC-UI-040
  Scenario Outline: Checkout is blocked when <missing>
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer submits the checkout form with first name "<first>", last name "<last>" and postal code "<postal>"
    Then the checkout error "<error>" is shown

    Examples:
      | missing                    | first | last | postal | error                          |
      | the first name is missing  |       | Doe  | 34000  | Error: First Name is required  |
      | the last name is missing   | Jane  |      | 34000  | Error: Last Name is required   |
      | the postal code is missing | Jane  | Doe  |        | Error: Postal Code is required |
      | every field is missing     |       |      |        | Error: First Name is required  |

  @TC-UI-041
  Scenario: The checkout error can be dismissed
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer submits the checkout form with first name "", last name "" and postal code ""
    And the customer dismisses the checkout error
    Then no checkout error is shown

  @TC-UI-042
  Scenario Outline: The checkout form accepts <case>
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer submits the checkout form with first name "<first>", last name "<last>" and postal code "<postal>"
    Then the checkout overview is displayed

    Examples:
      | case                         | first   | last        | postal   |
      | Turkish characters           | Çağrı   | Şahinoğlu   | 34000    |
      | an apostrophe and a hyphen   | D'Arcy  | Smith-Jones | 10001    |
      | a postal code with letters   | Jane    | Doe         | SW1A 1AA |
      | 50-character names           | [ax50]  | [bx50]      | 12345    |
      | single-character values      | J       | D           | 1        |

  @TC-UI-043
  Scenario: Cancelling on the information step returns to the cart
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer cancels the checkout information step
    Then the customer is on the cart page
    And the cart badge shows 1

  @TC-UI-044
  Scenario: The overview lists the products being bought
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the customer proceeds to checkout
    When the customer submits valid checkout information
    Then the overview lists the products:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |

  @TC-UI-045
  Scenario: Tax is 8% of the item total
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the customer proceeds to checkout
    When the customer submits valid checkout information
    Then the item total is "$39.98"
    And the tax is 8% of the item total
    And the order total is "$43.18"

  @TC-UI-046
  Scenario: Cancelling on the overview returns to the catalogue and keeps the cart
    Given the customer has added the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the customer proceeds to checkout
    And the customer submits valid checkout information
    When the customer cancels the checkout overview
    Then the product catalogue is displayed
    And the cart badge shows 2

  @smoke @TC-UI-047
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

  @TC-UI-048
  Scenario: Back Home after an order returns to an empty catalogue
    Given the customer has added the following products to the cart:
      | Sauce Labs Onesie |
    And the customer proceeds to checkout
    And the customer submits valid checkout information
    And the customer finishes the order
    When the customer goes back home
    Then the product catalogue is displayed
    And the cart is empty

  @TC-UI-049
  Scenario: Buying every product gives the correct totals
    Given the customer adds all products to the cart
    And the customer proceeds to checkout
    When the customer submits valid checkout information
    Then the item total is "$129.94"
    And the tax is 8% of the item total
    And the order total is "$140.34"
