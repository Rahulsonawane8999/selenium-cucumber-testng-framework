# Interview Guide - How to Explain This Project

## 1. Two-minute project introduction

> "I built a UI test automation framework for an e-commerce web application (SauceDemo) using **Java, Selenium WebDriver 4, TestNG, Cucumber BDD and the Page Object Model**, with Maven as the build tool.
>
> Test scenarios are written in **Gherkin feature files**, so business analysts and manual testers can read them. **Step definitions** map each Gherkin step to Java code, and that code calls **page objects**. Each page object holds the locators and actions for one page. All page objects extend a **BasePage** that wraps common actions with **explicit waits**.
>
> The WebDriver is created by a **DriverFactory** using **ThreadLocal**, so scenarios run **in parallel** through TestNG's parallel DataProvider. Configuration such as URL, browser, headless mode and timeouts lives in a properties file and can be overridden from the command line, which is how the CI pipeline passes the browser and tags.
>
> **Hooks** open and close the browser for every scenario and attach screenshots on failure. Reporting uses **Extent Reports** (HTML dashboard and PDF) plus the Cucumber HTML/JSON reports. Failed scenarios are written to a rerun file and can be re-executed with a separate runner.
>
> It covers **28 scenarios** across login, product sorting, cart and checkout, including a full end-to-end order with price and tax calculations. It runs on **GitHub Actions** on every push, nightly, and on demand with selectable tags and browser."

---

## 2. Walk-through order (when they ask "show me the code")

1. `login.feature` / `checkout.feature`: show the Gherkin, tags, Background, Scenario Outline, DataTable.
2. `CheckoutSteps.java`: step definitions use constructor injection of `TestContext`, and the assertions use TestNG `Assert`.
3. `CheckoutOverviewPage.java` / `BasePage.java`: POM, `By` locators, explicit waits, `BigDecimal` price checks.
4. `DriverFactory.java`: ThreadLocal, browser switch, ChromeOptions, headless.
5. `Hooks.java`: `@Before`, `@AfterStep` failure screenshot, `@After` quit.
6. `TestRunner.java`: `@CucumberOptions` (features, glue, tags, plugins) and the parallel `@DataProvider`.
7. `testng.xml` / `pom.xml`: thread count, Surefire, dependencies.
8. `sample-reports/SparkReport.html` and `.github/workflows/ci.yml`.

---

## 3. Likely interview questions and answers

**Q: Why use the Page Object Model?**
It separates *what* the test does (step definitions) from *how* the page works (locators and actions). If a locator changes, I fix it in one place. Code is reusable and readable. In this project every page class extends `BasePage`, which provides `click`, `type` and `text` with built-in explicit waits.

**Q: Did you use PageFactory (@FindBy)?**
No. I used `By` locators with explicit waits. PageFactory proxies elements lazily and can cause `StaleElementReferenceException` with dynamic pages. Also, `By` + `WebDriverWait` is the approach the Selenium team recommends. I can explain PageFactory with `@FindBy` and `PageFactory.initElements(driver, this)` if needed.

**Q: How do you handle synchronisation?**
Only **explicit waits** (`WebDriverWait` + `ExpectedConditions` such as `visibilityOfElementLocated` and `elementToBeClickable`) inside `WaitUtils`. The implicit wait is set to 0, because mixing implicit and explicit waits gives unpredictable timeouts. I never use `Thread.sleep`.

**Q: How does parallel execution work?**
`TestRunner` overrides `scenarios()` with `@DataProvider(parallel = true)`, so each scenario is a separate TestNG test on its own thread. `data-provider-thread-count="3"` in `testng.xml` controls the thread count. Each thread gets its own browser because `DriverFactory` stores the driver in a `ThreadLocal<WebDriver>`. Without ThreadLocal, threads would share one driver and interfere with each other.

**Q: How do step definition classes share data?**
Through **dependency injection with PicoContainer**. Every step class takes `TestContext` in its constructor. Cucumber creates one `TestContext` per scenario and injects the same instance into all step classes. Example: `ProductSteps` stores the inventory price in the context, then compares it on the details page.

**Q: What are Hooks? What's the order?**
`@Before` runs before every scenario (open browser), `@AfterStep` runs after each step (screenshot if failed), and `@After` runs after every scenario (final screenshot, quit browser). The `order` attribute controls sequence: for `@After`, the higher number runs first, so the screenshot (order 1) is taken before quit (order 0).

**Q: Background vs Scenario Outline vs DataTable?**
- **Background:** common steps that run before every scenario in a feature (e.g. login).
- **Scenario Outline + Examples:** the same scenario runs once per Examples row (data-driven), e.g. 4 invalid login combinations.
- **DataTable:** passes a list or table into a single step, e.g. the list of products to add to the cart.

**Q: How do you run only smoke tests?**
With tags: `mvn test -Dcucumber.filter.tags="@smoke"`. Tags can be combined: `"@regression and not @checkout"`.

**Q: How do you handle failed tests?**
1. A screenshot is attached to the report on failure.
2. The `rerun:test-output/failed_scenarios.txt` plugin records the failed scenarios.
3. `mvn test -Dsuite=testng-rerun.xml` runs `FailedTestRunner`, which reads that file and re-executes only those scenarios. The CI pipeline does this automatically.
4. Log4j2 logs show which scenario ran on which thread.

**Q: How does cross-browser testing work?**
`DriverFactory` switches on the `browser` property (chrome/firefox/edge). Run with `-Dbrowser=firefox`. Selenium Manager (built into Selenium 4.6+) downloads the matching driver, so WebDriverManager isn't needed.

**Q: How did you validate the checkout amounts?**
I read each item price, the item total, the tax and the total, and parse them to `BigDecimal` (not `double`, to avoid floating-point rounding errors). I assert that *item total = sum of item prices* and *total = item total + tax*.

**Q: How is the framework integrated with CI/CD?**
GitHub Actions (`.github/workflows/ci.yml`) runs on push/PR, nightly by cron, and manually with chosen tags and browser. It runs headless, reruns failures, and uploads reports as artifacts. The same commands work in Jenkins (`mvn test -Dcucumber.filter.tags=...`), and Jenkins can publish `cucumber.json` with the Cucumber Reports plugin.

**Q: What challenges did you face?**
- **Chrome password-leak popup** after login blocked clicks. I fixed it by disabling the password manager via ChromeOptions prefs.
- **Parallel runs sharing a driver:** solved with ThreadLocal.
- **Finding a product's button among 6 similar cards:** I locate the product card by its name, then find the button inside that card (scoped search), instead of using fragile indexed XPaths.
- **Flaky waits:** I replaced implicit waits with explicit waits only.
- **Flaky test in CI (StaleElementReferenceException):** after clicking "Back to products", the check sometimes found an element from the *previous* page just before navigation finished. I fixed it by waiting for the URL to change first, then for an element that only exists on the products page (`inventory-list`). I verified the fix with 5 consecutive green runs.

**Q: Did you check for duplicate steps or duplicate code?**
Yes, in four ways:
1. **Duplicate step definitions:** Cucumber itself fails the run with `DuplicateStepDefinitionException` if two methods have the same expression, and with `AmbiguousStepDefinitionsException` if one Gherkin line matches two methods. The suite runs green, so there are none.
2. **Undefined steps:** a dry run (`-Dcucumber.execution.dry-run=true`) checks every Gherkin line has a step definition without opening a browser.
3. **Unused steps/methods:** I checked that every one of the 42 step definitions is used by at least one Gherkin line, and every public page method is called. I removed the dead helpers I found and added scenarios for the rest, which also raised coverage.
4. **Duplicate code:** PMD's copy-paste detector (`mvn pmd:cpd-check`) reports no duplicated blocks.

Reuse is intentional: 102 Gherkin lines map to only 42 methods. For example, "the user opens the cart" is reused in 10 places and "the cart badge should show {int}" in 11. Steps are parameterised (`{string}`, `{int}`) instead of copied, and common logic lives in `BasePage`, so nothing is written twice.

**Q: Why is the Extent step count higher than Cucumber's?**
Extent also lists `@After` hooks (the final screenshot) as an entry in each scenario, so it shows one extra entry per scenario. Cucumber's own count (144) is the real number of Gherkin steps.

**Q: What would you add next?**
API tests with REST Assured (e.g. create test data via API), Selenium Grid / Docker for scaling, Allure reports, retry analyzer for flaky tests, and visual testing.

---

## 4. Key numbers to remember
- **28 scenarios**, **144 steps executed**, **42 step definitions** (each used, none duplicated), 4 feature files, 9 page classes (including BasePage and HeaderComponent), 4 step-definition classes
- Functional coverage about **83%** (35 of 42 test conditions), **100%** of the purchase flow
- **3 parallel threads**, full suite runs in about **45 seconds** headless
- Reports: **Extent Spark HTML, Extent PDF, Cucumber HTML, Cucumber JSON**
- Browsers: Chrome, Firefox, Edge
