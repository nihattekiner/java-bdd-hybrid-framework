@ui @known-bug
Feature: Known defects in Swag Labs special-purpose accounts
  Swag Labs ships accounts with deliberate defects. Each scenario below states the CORRECT
  behaviour, so it fails while the defect exists. The tag @known-bug keeps them out of the
  default run; every scenario is documented in docs/BUG_REPORTS.md under its BUG id.

  @BUG-UI-001
  Scenario: Every product shows its own image for problem_user
    Given the customer is signed in as "problem_user"
    Then every product shows a distinct image

  @BUG-UI-002
  Scenario: Sorting by name Z to A works for problem_user
    Given the customer is signed in as "problem_user"
    When the customer sorts products by "Name (Z to A)"
    Then the products are sorted by name in descending order

  @BUG-UI-003
  Scenario: problem_user can enter all checkout information
    Given the customer is signed in as "problem_user"
    And the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer enters first name "Jane", last name "Doe" and postal code "34000"
    Then the checkout form shows first name "Jane", last name "Doe" and postal code "34000"

  @BUG-UI-004
  Scenario: error_user can complete an order
    Given the customer is signed in as "error_user"
    And the customer has added the following products to the cart:
      | Sauce Labs Backpack |
    And the customer proceeds to checkout
    When the customer submits the checkout form with first name "Jane", last name "Doe" and postal code "34000"
    And the customer finishes the order
    Then the order confirmation "Thank you for your order!" is shown

  @BUG-UI-005
  Scenario: visual_user sees the published catalogue prices
    Given the customer is signed in as "visual_user"
    Then the catalogue shows the following prices:
      | product                           | price  |
      | Sauce Labs Backpack               | $29.99 |
      | Sauce Labs Bike Light             | $9.99  |
      | Sauce Labs Bolt T-Shirt           | $15.99 |
      | Sauce Labs Fleece Jacket          | $49.99 |
      | Sauce Labs Onesie                 | $7.99  |
      | Test.allTheThings() T-Shirt (Red) | $15.99 |

  @BUG-UI-006
  Scenario: performance_glitch_user signs in within the acceptable time
    Given the customer is on the login page
    When the customer signs in as "performance_glitch_user"
    Then the product catalogue is displayed within the acceptable sign-in time
