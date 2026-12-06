@products @regression
Feature: Product catalogue
  As a logged-in customer
  I want to view and sort products
  So that I can find what I want to buy

  Background:
    Given the user is logged in as "standard_user"

  @smoke
  Scenario: All products are displayed on the inventory page
    Then 6 products should be displayed

  Scenario: Sort products by name from Z to A
    When the user sorts products by "Name (Z to A)"
    Then the products should be sorted by name in descending order

  Scenario: Sort products by name from A to Z
    When the user sorts products by "Name (A to Z)"
    Then the products should be sorted by name in ascending order

  Scenario: Sort products by price from low to high
    When the user sorts products by "Price (low to high)"
    Then the products should be sorted by price in ascending order

  Scenario: Sort products by price from high to low
    When the user sorts products by "Price (high to low)"
    Then the products should be sorted by price in descending order

  Scenario: Product details page shows the same name and price as the inventory
    When the user opens the product details of "Sauce Labs Backpack"
    Then the product details page should show "Sauce Labs Backpack" with the same price as the inventory
    When the user goes back to the products page
    Then the user should be redirected to the products page
