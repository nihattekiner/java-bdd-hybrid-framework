@ui
Feature: Customer sign-in
  As a Swag Labs customer
  I want to sign in with my account
  So that I can browse and buy products

  Input placeholders: [space] = one space character, [ax300] = "a" repeated 300 times.

  Background:
    Given the customer is on the login page

  @regression @TC-UI-001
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

  @regression @TC-UI-002
  Scenario: Locked-out account is denied access with a clear message
    When the customer signs in as "locked_out_user"
    Then the login error "Epic sadface: Sorry, this user has been locked out." is shown
    And the login page is displayed

  @regression @TC-UI-003
  Scenario Outline: Sign-in is rejected for <case>
    When the customer signs in with username "<username>" and password "<password>"
    Then the login error "<error>" is shown
    And the login page is displayed

    Examples: Missing input
      | case              | username      | password     | error                              |
      | empty username    |               | secret_sauce | Epic sadface: Username is required |
      | empty password    | standard_user |              | Epic sadface: Password is required |
      | both fields empty |               |              | Epic sadface: Username is required |

    Examples: Wrong credentials
      | case                      | username      | password       | error                                                                     |
      | wrong password            | standard_user | wrong_password | Epic sadface: Username and password do not match any user in this service |
      | unknown user              | unknown_user  | secret_sauce   | Epic sadface: Username and password do not match any user in this service |
      | single-character password | standard_user | s              | Epic sadface: Username and password do not match any user in this service |
      | single-character username | s             | secret_sauce   | Epic sadface: Username and password do not match any user in this service |

    Examples: Case sensitivity and whitespace
      | case                         | username              | password            | error                                                                     |
      | password in upper case       | standard_user         | SECRET_SAUCE        | Epic sadface: Username and password do not match any user in this service |
      | username in upper case       | STANDARD_USER         | secret_sauce        | Epic sadface: Username and password do not match any user in this service |
      | username with leading space  | [space]standard_user  | secret_sauce        | Epic sadface: Username and password do not match any user in this service |
      | username with trailing space | standard_user[space]  | secret_sauce        | Epic sadface: Username and password do not match any user in this service |
      | password with trailing space | standard_user         | secret_sauce[space] | Epic sadface: Username and password do not match any user in this service |
      | whitespace-only username     | [space][space][space] | secret_sauce        | Epic sadface: Username and password do not match any user in this service |

    Examples: Hostile and unusual input
      | case                    | username                  | password     | error                                                                     |
      | SQL injection           | ' OR '1'='1               | ' OR '1'='1  | Epic sadface: Username and password do not match any user in this service |
      | script tag              | <script>alert(1)</script> | secret_sauce | Epic sadface: Username and password do not match any user in this service |
      | 300-character username  | [ax300]                   | secret_sauce | Epic sadface: Username and password do not match any user in this service |
      | non-ASCII username      | kullanıcı_ş               | secret_sauce | Epic sadface: Username and password do not match any user in this service |

  @regression @TC-UI-004
  Scenario: The login error can be dismissed
    When the customer signs in with username "" and password ""
    And the customer dismisses the login error
    Then no login error is shown

  @regression @TC-UI-005
  Scenario: The password is masked while typing
    Then the password field masks the input

  @regression @TC-UI-006
  Scenario: The customer can sign in with the Enter key
    When the customer signs in as "standard_user" using the Enter key
    Then the product catalogue is displayed

  @regression @TC-UI-007
  Scenario Outline: Protected page <page> requires sign-in
    When the customer opens "<page>" without signing in
    Then the login error "<error>" is shown
    And the login page is displayed

    Examples:
      | page                      | error                                                                             |
      | /inventory.html           | Epic sadface: You can only access '/inventory.html' when you are logged in.       |
      | /inventory-item.html?id=4 | Epic sadface: You can only access '/inventory-item.html' when you are logged in.  |
      | /cart.html                | Epic sadface: You can only access '/cart.html' when you are logged in.            |
      | /checkout-step-one.html   | Epic sadface: You can only access '/checkout-step-one.html' when you are logged in. |
      | /checkout-step-two.html   | Epic sadface: You can only access '/checkout-step-two.html' when you are logged in. |
      | /checkout-complete.html   | Epic sadface: You can only access '/checkout-complete.html' when you are logged in. |
