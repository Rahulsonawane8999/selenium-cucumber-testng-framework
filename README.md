# SauceDemo UI Automation Framework

![Java](https://img.shields.io/badge/Java-17-orange) ![Selenium](https://img.shields.io/badge/Selenium-4-green) ![TestNG](https://img.shields.io/badge/TestNG-7-red) ![Cucumber](https://img.shields.io/badge/Cucumber-BDD-brightgreen) ![Maven](https://img.shields.io/badge/Build-Maven-blue)

This framework automates end-to-end UI tests for the [SauceDemo](https://www.saucedemo.com) e-commerce application. It uses **Java, Selenium WebDriver, TestNG, Cucumber BDD and the Page Object Model (POM)**.

It covers the main user journeys of an online shop: **login → browse/sort products → cart → checkout → order confirmation**. It produces **Extent Spark (HTML), Extent PDF and Cucumber HTML/JSON reports**, with screenshots embedded.

---

## Table of contents
1. [Tech stack](#tech-stack)
2. [Framework architecture](#framework-architecture)
3. [Project structure](#project-structure)
4. [Test coverage](#test-coverage)
5. [How to run](#how-to-run)
6. [Reports](#reports)
7. [Key framework features](#key-framework-features)
8. [CI/CD - GitHub Actions](#cicd---github-actions)
9. [Interview guide](docs/INTERVIEW_GUIDE.md)

---

## Tech stack

| Layer | Tool | Purpose |
|---|---|---|
| Language | Java 17 | Test code |
| Browser automation | Selenium WebDriver 4 | Drives Chrome / Firefox / Edge (drivers via Selenium Manager) |
| BDD | Cucumber 7 (Gherkin) | Business-readable test scenarios |
| Test runner | TestNG 7 | Execution, parallel runs, assertions |
| Dependency injection | Cucumber PicoContainer | Shares state between step-definition classes |
| Design pattern | Page Object Model | One class per page; locators + actions |
| Reporting | Extent Reports 5 (Spark + PDF), Cucumber HTML/JSON | Execution reports with screenshots |
| Logging | Log4j2 | Console + `logs/automation.log` |
| Build | Maven | Dependencies and test execution |
| CI | GitHub Actions | Runs on push/PR, nightly, and on demand |

---

## Framework architecture

```
           ┌──────────────────────────────┐
           │  Feature files (Gherkin)     │  login / products / cart / checkout
           └──────────────┬───────────────┘
                          │ matched by
           ┌──────────────▼───────────────┐
           │  Step definitions            │  LoginSteps, CartSteps, ...
           │  (TestContext via DI)        │
           └──────────────┬───────────────┘
                          │ calls
           ┌──────────────▼───────────────┐
           │  Page objects (POM)          │  LoginPage, ProductsPage, CartPage, ...
           │  extend BasePage             │  locators + reusable actions + waits
           └──────────────┬───────────────┘
                          │ uses
           ┌──────────────▼───────────────┐
           │  DriverFactory (ThreadLocal) │  Chrome / Firefox / Edge, headless
           │  ConfigReader, WaitUtils     │
           └──────────────────────────────┘

TestRunner (TestNG + Cucumber) ── Hooks (@Before / @AfterStep / @After) ── Reports (Extent + Cucumber)
```

**Execution flow:** `mvn test` → Surefire reads `testng.xml` → `TestRunner` → Cucumber picks up the feature files → `@Before` hook opens the browser → steps call page objects → `@AfterStep` attaches a screenshot if a step fails → `@After` closes the browser → the reports are generated.

---

## Project structure

```
selenium-cucumber-testng-framework
├── pom.xml                         # Dependencies & Surefire config
├── testng.xml                      # Main suite (parallel thread count)
├── testng-rerun.xml                # Suite to rerun only failed scenarios
├── testng-demo.xml                 # Sequential suite for live demo runs
├── .github/workflows/ci.yml        # GitHub Actions pipeline
├── sample-reports/                 # Reports from a real run (open in browser)
├── docs/INTERVIEW_GUIDE.md         # How to explain this project in an interview
└── src
    ├── main/java/com/saucedemo
    │   ├── config/ConfigReader.java        # Reads config.properties (+ -D overrides)
    │   ├── driver/DriverFactory.java       # ThreadLocal WebDriver, browser options
    │   ├── pages/                          # Page Object Model
    │   │   ├── BasePage.java               # Common actions: click, type, text, waits
    │   │   ├── HeaderComponent.java        # Cart icon, badge, burger menu, logout
    │   │   ├── LoginPage.java
    │   │   ├── ProductsPage.java
    │   │   ├── ProductDetailsPage.java
    │   │   ├── CartPage.java
    │   │   ├── CheckoutInformationPage.java
    │   │   ├── CheckoutOverviewPage.java
    │   │   └── CheckoutCompletePage.java
    │   └── utils/                          # WaitUtils, ScreenshotUtils, PriceUtils
    └── test
        ├── java/com/saucedemo
        │   ├── context/TestContext.java    # Scenario-scoped shared state (PicoContainer)
        │   ├── hooks/Hooks.java            # Browser setup/teardown, screenshots
        │   ├── runners/TestRunner.java     # Cucumber + TestNG runner (parallel)
        │   ├── runners/FailedTestRunner.java
        │   └── stepdefinitions/            # LoginSteps, ProductSteps, CartSteps, CheckoutSteps
        └── resources
            ├── features/                   # login, products, cart, checkout .feature files
            ├── config/config.properties    # URL, browser, headless, timeouts
            ├── extent.properties           # Extent report output settings
            ├── extent-config.xml           # Report title/theme
            └── log4j2.xml
```

---

## Test coverage

**28 automated scenarios** (144 Gherkin steps executed, 42 unique step definitions) in 4 features. Tags: `@smoke`, `@regression`, `@e2e`, `@login`, `@products`, `@cart`, `@checkout`.

| Feature | Scenarios | What is verified |
|---|---|---|
| **Login** (8) | Valid login, locked-out user, 4 invalid/missing credential combinations (Scenario Outline), logout, direct URL access without login | Redirect, page title, exact error messages, session protection |
| **Products** (6) | Product count, sort Name A→Z / Z→A, Price low→high / high→low, product details | Sorting correctness (list compare), details price = inventory price |
| **Cart** (7) | Add one, add many (DataTable), add from product details page, remove from cart, remove from inventory, Reset App State, continue shopping | Cart badge count, button state, cart contents |
| **Checkout** (7) | Full end-to-end purchase, 3 mandatory-field validations (Scenario Outline), cancel on information page, cancel on overview page, back home | Item total = sum of prices, **Total = Item total + Tax**, confirmation header and text, cart cleared |

---

## How to run

**Prerequisites:** Java 17+, Maven 3.6+, and Chrome (or Firefox/Edge). You don't need to download a driver; Selenium Manager handles it.

```bash
git clone <this-repo-url>
cd selenium-cucumber-testng-framework

# Run all tests (headless Chrome by default)
mvn clean test

# Watch the browser
mvn clean test -Dheadless=false

# Run only smoke tests / a single feature by tag
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@checkout and not @e2e"

# Cross-browser
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge

# Demo mode: visible browser, one scenario at a time, each element highlighted
# (red = click/type, green = verification) with a short pause
mvn clean test -Dsuite=testng-demo.xml -Dheadless=false -Ddemo.mode=true

# Duplicate-code check (PMD copy-paste detector)
mvn pmd:cpd-check

# Re-run only the scenarios that failed in the last run
mvn test -Dsuite=testng-rerun.xml
```

Parallel execution: change `data-provider-thread-count` in `testng.xml` (default **3** browsers at once).

You can also run from an IDE (IntelliJ/Eclipse): right-click `testng.xml` or `TestRunner.java` → **Run**.

---

## Reports

After a run, the reports are in `test-output/`:

| Report | Location |
|---|---|
| Extent Spark HTML (dashboard, screenshots) | `test-output/ExtentReport/SparkReport.html` |
| Extent PDF | `test-output/ExtentReport/PdfReport.pdf` |
| Cucumber HTML | `test-output/cucumber-reports/cucumber.html` |
| Cucumber JSON (for Jenkins/other tools) | `test-output/cucumber-reports/cucumber.json` |
| Failed scenarios list (for rerun) | `test-output/failed_scenarios.txt` |
| Execution log | `logs/automation.log` |

A **real run's report is committed** in [`sample-reports/`](sample-reports): 28/28 scenarios passed. Download the folder and open `SparkReport.html` in a browser, or open `PdfReport.pdf`.

![Extent dashboard](docs/images/extent-dashboard.png)
![Extent scenario with screenshot](docs/images/extent-scenario.png)

---

## Key framework features

- **Page Object Model + BasePage:** locators are `private static final By` fields, and pages expose business actions (`loginAs`, `addToCart`, `checkout`). The tests never touch Selenium directly.
- **Fluent page navigation:** actions that move to another page return that page object (e.g. `loginAs()` returns `ProductsPage`).
- **Explicit waits only:** `WebDriverWait` + `ExpectedConditions` in `WaitUtils`. The implicit wait is 0 to avoid mixing the two wait types.
- **Thread-safe parallel execution:** `ThreadLocal<WebDriver>` in `DriverFactory`, plus `@DataProvider(parallel = true)` in the runner.
- **Dependency injection:** PicoContainer gives each scenario its own `TestContext`, shared between step classes (no static state).
- **Config-driven:** `config.properties`, and any key can be overridden with `-Dkey=value` (useful in CI).
- **Cross-browser:** Chrome, Firefox and Edge, in headless or headed mode.
- **Screenshots:** attached automatically on step failure, plus a final-state screenshot for passed scenarios as evidence.
- **Failed-scenario rerun:** the `rerun` plugin writes the failed scenarios, and `FailedTestRunner` re-executes them.
- **Data-driven tests:** Scenario Outlines with Examples tables, and Cucumber DataTables.
- **Exact money checks:** prices are parsed to `BigDecimal` to verify totals and tax without floating-point errors.
- **Demo mode:** highlights each element and pauses, so you can walk someone through a run live.
- **No duplicate or unused code:** every Gherkin step matches exactly one step definition, every step definition is used, and the PMD copy-paste detector finds no duplicated blocks.
- **Logging:** Log4j2 writes to the console and to a file.

---

## CI/CD - GitHub Actions

`.github/workflows/ci.yml` runs the suite:
- on every **push / pull request** to `main`
- **nightly** at 02:00 IST (full regression)
- **manually** (Actions tab → *Run workflow*), where you choose the **Cucumber tags** and **browser**

If tests fail, it re-runs only the failed scenarios. It always uploads `test-output/` (all reports) as a downloadable **artifact**.
