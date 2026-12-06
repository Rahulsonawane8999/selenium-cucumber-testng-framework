@login @regression
Feature: Login
  As a registered SauceDemo customer
  I want to log in with my credentials
  So that I can browse and buy products

  Background:
    Given the user is on the login page

  @smoke
  Scenario: Successful login with a valid standard user
    When the user logs in with username "standard_user" and the valid password
    Then the user should be redirected to the products page
    And the page title should be "Products"

  Scenario: Locked out user cannot log in
    When the user logs in with username "locked_out_user" and the valid password
    Then the login error message should be "Epic sadface: Sorry, this user has been locked out."

  Scenario Outline: Login fails with invalid or missing credentials
    When the user logs in with username "<username>" and password "<password>"
    Then the login error message should be "<error>"

    Examples:
      | username      | password       | error                                                                     |
      | invalid_user  | secret_sauce   | Epic sadface: Username and password do not match any user in this service |
      | standard_user | wrong_password | Epic sadface: Username and password do not match any user in this service |
      |               | secret_sauce   | Epic sadface: Username is required                                        |
      | standard_user |                | Epic sadface: Password is required                                        |

  @smoke
  Scenario: User can log out
    Given the user is logged in as "standard_user"
    When the user logs out
    Then the login page should be displayed

  Scenario: Inventory page is protected when not logged in
    When the user opens the inventory page directly without logging in
    Then the login error message should be "Epic sadface: You can only access '/inventory.html' when you are logged in."
