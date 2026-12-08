@ui
Feature: Customer sign-in
  As a Swag Labs customer
  I want to sign in with my account
  So that I can browse and buy products

  Background:
    Given the customer is on the login page

  @regression
  Scenario Outline: Accepted account "<user>" can sign in
    When the customer signs in as "<user>"
    Then the product catalogue is displayed

    @smoke
    Examples: Primary account
      | user          |
      | standard_user |

    Examples: Special-purpose accounts
      | user                    |
      | problem_user            |
      | performance_glitch_user |
      | error_user              |
      | visual_user             |

  @regression
  Scenario: Locked-out account is denied access with a clear message
    When the customer signs in as "locked_out_user"
    Then the login error "Epic sadface: Sorry, this user has been locked out." is shown
    And the login page is displayed

  @regression
  Scenario Outline: Sign-in is rejected for <case>
    When the customer signs in with username "<username>" and password "<password>"
    Then the login error "<error>" is shown
    And the login page is displayed

    Examples:
      | case           | username      | password     | error                                                                     |
      | wrong password | standard_user | not_the_pass | Epic sadface: Username and password do not match any user in this service |
      | unknown user   | ghost_user    | secret_sauce | Epic sadface: Username and password do not match any user in this service |
      | empty username |               | secret_sauce | Epic sadface: Username is required                                        |
      | empty password | standard_user |              | Epic sadface: Password is required                                        |
