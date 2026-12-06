@checkout @regression
Feature: Checkout
  As a logged-in customer with products in my cart
  I want to complete the checkout
  So that my order is placed

  Background:
    Given the user is logged in as "standard_user"

  @smoke @e2e
  Scenario: Complete end-to-end purchase of multiple products
    Given the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the user opens the cart
    When the user proceeds to checkout
    And the user enters checkout information "Rahul", "Sonawane" and "411001"
    And the user continues to the overview
    Then the overview should list the following products:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the item total should equal the sum of the product prices
    And the total should equal item total plus tax
    When the user finishes the order
    Then the order confirmation header should be "Thank you for your order!"
    And the order confirmation text should be "Your order has been dispatched, and will arrive just as fast as the pony can get there!"
    And the cart badge should show 0

  Scenario Outline: Checkout information validation
    Given the user adds "Sauce Labs Backpack" to the cart
    And the user opens the cart
    When the user proceeds to checkout
    And the user enters checkout information "<first>", "<last>" and "<zip>"
    And the user clicks continue on the information page
    Then the checkout error message should be "<error>"

    Examples:
      | first | last     | zip    | error                          |
      |       | Sonawane | 411001 | Error: First Name is required  |
      | Rahul |          | 411001 | Error: Last Name is required   |
      | Rahul | Sonawane |        | Error: Postal Code is required |

  Scenario: Cancel checkout returns to the cart
    Given the user adds "Sauce Labs Backpack" to the cart
    And the user opens the cart
    When the user proceeds to checkout
    And the user cancels checkout
    Then the page title should be "Your Cart"
    And the cart should contain only the following products:
      | Sauce Labs Backpack |

  Scenario: Cancel on the overview page returns to the products page
    Given the user adds "Sauce Labs Backpack" to the cart
    And the user opens the cart
    When the user proceeds to checkout
    And the user enters checkout information "Rahul", "Sonawane" and "411001"
    And the user continues to the overview
    And the user cancels on the overview page
    Then the user should be redirected to the products page
    And the cart badge should show 1

  Scenario: Back home after placing an order
    Given the user adds "Sauce Labs Onesie" to the cart
    And the user opens the cart
    When the user proceeds to checkout
    And the user enters checkout information "Rahul", "Sonawane" and "411001"
    And the user continues to the overview
    And the user finishes the order
    And the user clicks back home
    Then the user should be redirected to the products page
    And the cart badge should show 0
