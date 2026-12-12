# SauceDemo – Selenium / Java

Selenium WebDriver + TestNG (Java 17, Maven) version of the Playwright project in `../souceDemoAutomation`.
It runs the same 29 tests against <https://www.saucedemo.com/>, in the same three suites, with the same page objects and test data.

## Prerequisites

- JDK 17 or newer (`java -version`)
- Maven 3.8+ (`mvn -v`), or open the folder in IntelliJ / Eclipse as a Maven project
- Google Chrome installed (Firefox is optional)
- Internet access to saucedemo.com

No driver download is needed: **Selenium Manager** (built into Selenium 4) fetches the right chromedriver/geckodriver on the first run.

## Run

```bash
mvn test                              # core suite (5 tests), headless Chrome
mvn test -Dsuite=regression           # regression suite (18 tests)
mvn test -Dsuite=defects              # known-defect suite (6 tests, expected to FAIL until the bugs are fixed)
mvn test -Dsuite=all                  # all three suites in one run (exits red because of the defect tests)
mvn test -Dsuite=smoke                # only the E2E purchase journey
mvn test -Dheadless=false             # watch it run in a real Chrome window
mvn test -Dbrowser=firefox            # run on Firefox
mvn test -Dtest=LoginTest             # one class (ignores the suite file)
mvn test -Dtest=CatalogueTest#tc07*   # one method
```

In Windows PowerShell, if Maven ignores a `-D` option, wrap it in quotes: `mvn test "-Dsuite=regression"`.

Settings (each can be a `-D` property or an environment variable):

| Property | Env var | Default |
|---|---|---|
| `baseUrl` | `BASE_URL` | `https://www.saucedemo.com` |
| `password` | `SAUCE_PASSWORD` | `secret_sauce` |
| `browser` | `BROWSER` | `chrome` (or `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `suite` | `SUITE` | `core` (`regression`, `defects`, `all`, `smoke`) |

## Reports

- TestNG/Surefire HTML + XML: `target/surefire-reports-<suite>/` (open `index.html` or `emailable-report.html`)
- On failure, a screenshot and the page HTML: `target/failure-artifacts-<suite>/`

## Project layout

```
pom.xml                                   Selenium 4 + TestNG 7; -Dsuite picks src/test/resources/testng-<suite>.xml
src/test/resources/testng-*.xml           core, regression, defects, all, smoke suites (parallel by method, 4 threads)
src/test/java/com/saucedemo/
  pages/        LoginPage, InventoryPage, HeaderComponent, ProductDetailPage, CartPage,
                CheckoutInfoPage, CheckoutOverviewPage, CheckoutCompletePage, LineItem(s), BasePage
  base/         BaseTest            – fresh browser per test, page objects, loggedIn(), step()
  data/         TestData            – users, products, customer, TAX_RATE
  utils/        Config, DriverFactory, Expect, Eventually, Locators, Money
  listeners/    FailureArtifactsListener, RetryAnalyzer, RetryTransformer
  tests/        CheckoutE2ETest, NegativeTest                       (core)
  tests/regression/  CatalogueTest, CheckoutRegressionTest, LoginTest, SessionTest
  tests/defects/     KnownDefectsTest
.github/workflows/selenium.yml            GitHub Actions CI: core + regression block the build, defects are informational
```

## How the Playwright ideas map to Selenium

| Playwright | This project |
|---|---|
| `page.getByTestId('x')` with `testIdAttribute: 'data-test'` | `Locators.testId("x")` → `[data-test='x']` |
| `getByRole('button', { name: 'Add to cart' })` | `Locators.buttonNamed("Add to cart")` (XPath on visible text) |
| `locator.filter({ has: ... })` (item card by name) | `InventoryPage.item(name)` XPath predicate |
| Auto-waiting actions | `BasePage.click/fill/visible` use `WebDriverWait` |
| `expect(locator).toHaveText/toHaveCount/toBeHidden`, `toHaveURL` | `Expect` – polls up to 5 s, then asserts (`Eventually`) |
| `expect.soft(...)` | `Expect.soft(driver, softAssert)` + `softAssert.assertAll()` |
| fixtures (`loggedIn`, page objects) | `BaseTest` (`loggedIn()`, `cartPage()` …) |
| `test.step()` | `step("name", () -> { ... })` |
| `for (...) test(...)` parameterised tests | TestNG `@DataProvider` |
| `test.use({ viewport: 375×667 })` | `DriverFactory.setViewport` (Chrome DevTools device metrics) |
| `SUITE=regression` + `testMatch` | `-Dsuite=regression` → `testng-regression.xml` |
| `retries: CI ? 1 : 0` (not for defects) | `RetryAnalyzer` via `RetryTransformer` |
| `screenshot: 'only-on-failure'` | `FailureArtifactsListener` |
| New browser context per test | New WebDriver per test (`ThreadLocal`, safe in parallel) |

Two Selenium-specific choices worth knowing:

- **No implicit wait.** Every wait is explicit. Mixing implicit and explicit waits makes timings unpredictable, and it would also slow down checks that expect something to be *absent* (count 0, hidden).
- **Page objects are not stored in test fields.** TestNG runs methods of one class in parallel on the same instance, so `cartPage()` builds a page object from the current thread's driver each time.
