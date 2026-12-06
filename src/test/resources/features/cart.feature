@cart @regression
Feature: Shopping cart
  As a logged-in customer
  I want to add and remove products from my cart
  So that I control what I purchase

  Background:
    Given the user is logged in as "standard_user"

  @smoke
  Scenario: Add a single product to the cart
    When the user adds "Sauce Labs Backpack" to the cart
    Then the cart badge should show 1
    And the button for "Sauce Labs Backpack" should change to "Remove"
    When the user opens the cart
    Then the cart should contain only the following products:
      | Sauce Labs Backpack |

  Scenario: Add multiple products to the cart
    When the user adds the following products to the cart:
      | Sauce Labs Backpack     |
      | Sauce Labs Bike Light   |
      | Sauce Labs Bolt T-Shirt |
    Then the cart badge should show 3
    When the user opens the cart
    Then the cart should contain only the following products:
      | Sauce Labs Backpack     |
      | Sauce Labs Bike Light   |
      | Sauce Labs Bolt T-Shirt |

  Scenario: Remove a product from the cart page
    Given the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When the user opens the cart
    And the user removes "Sauce Labs Backpack" from the cart
    Then the cart should contain only the following products:
      | Sauce Labs Bike Light |
    And the cart badge should show 1

  Scenario: Remove a product from the inventory page
    Given the user adds "Sauce Labs Onesie" to the cart
    When the user removes "Sauce Labs Onesie" from the inventory page
    Then the cart badge should show 0
    And the button for "Sauce Labs Onesie" should change to "Add to cart"

  Scenario: Add a product to the cart from the product details page
    When the user opens the product details of "Sauce Labs Bolt T-Shirt"
    And the user adds the product to the cart from the details page
    Then the cart badge should show 1
    When the user opens the cart
    Then the cart should contain only the following products:
      | Sauce Labs Bolt T-Shirt |

  Scenario: Reset App State from the menu empties the cart
    Given the user adds the following products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the cart badge should show 2
    When the user resets the app state from the menu
    Then the cart badge should show 0

  Scenario: Continue shopping from the cart keeps the items
    Given the user adds "Sauce Labs Fleece Jacket" to the cart
    And the user opens the cart
    When the user clicks continue shopping
    Then the user should be redirected to the products page
    And the cart badge should show 1
