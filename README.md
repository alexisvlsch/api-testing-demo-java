# api-testing-demo-java

Final project of the course "Software Automatization in practice" (PPKE).
API tests for the "Electronics Store" Spring Boot JAR and UI tests for https://www.saucedemo.com/ (unrelated to the API, approved by the teacher). Results go to Allure, and Jenkins runs the tests in CI.

Repository: https://github.com/alexisvlsch/api-testing-demo-java (branch `master`)

## Tech stack

| Area | Tools |
| --- | --- |
| Language / build | Java 21, Gradle 9.9.0 (wrapper) |
| Test runner | JUnit Jupiter 6.1.3 |
| API | Rest Assured 5.5.0, Gson 2.11.0 |
| Assertions | AssertJ 3.27.7 |
| UI | Selenium 4.54.0 (Selenium Manager downloads the driver) |
| Reporting | Allure: Gradle plugin `io.qameta.allure` 4.3.0, allure-java 2.35.5 |
| Logging | SLF4J 2.0.17 + Logback 1.6.3 |
| CI | Jenkins LTS on Windows |

## Prerequisites

- JDK 21 (`java -version`). Gradle does not need to be installed: the wrapper downloads Gradle 9.9.0.
- Internet access on the first run (Gradle distribution, Maven Central dependencies, browser driver through Selenium Manager).
- Free port 8080 for the SUT (API tests only).
- Chrome, Firefox or Edge installed for the UI tests.

## Run the SUT

The API tests need the store to be running. They do not start it themselves. The UI tests do not need it.

From the repository root:

```bash
java -jar electronics-store-0.0.1-SNAPSHOT.jar
```

- Port: 8080
- Base URI: `http://localhost:8080/api/api` (two `/api` segments: the context path plus the controller prefix)
- Swagger UI: http://localhost:8080/api/swagger-ui/index.html
- Quick check: `curl http://localhost:8080/api/api/products`

If port 8080 is busy, start the JAR with `--server.port=18080` and pass `"-DbaseUri=http://localhost:18080/api/api"` to Gradle.

The SUT keeps its state (carts, orders, stock, spending) in memory. Restart it to reset that state.

## Run the tests

These are Windows commands. On Linux/macOS, use `./gradlew` instead.

Always keep `--rerun`. The Gradle build cache is on, and without `--rerun` the test results can be restored `FROM-CACHE`, so no tests run.

| Goal | Command |
| --- | --- |
| All tests | `gradlew.bat clean test --rerun` |
| API only | `gradlew.bat clean test --rerun "-Ptag=api"` |
| UI only | `gradlew.bat clean test --rerun "-Ptag=ui"` |
| One class | `gradlew.bat clean test --rerun --tests "com.testautomation.tests.ProductApiTest"` |

In PowerShell, write `.\gradlew.bat` and keep the quotes around the `-P` / `-D` arguments.

Options you can add to any command:

| Option | Effect |
| --- | --- |
| `"-Dheadless=true"` | Run the browser headless |
| `"-Dbrowser=firefox"` / `"-Dbrowser=edge"` | Use another browser |
| `"-Pparallel=false"` | Run sequentially. By default, test classes run in parallel (4 threads) and methods of one class run in the same thread |
| `"-Denv=qa"` | Load `env/qa.properties` (default: `dev`) |
| `"-DbaseUri=http://localhost:18080/api/api"` | Override the API base URI |
| `"-Dtest.productId=<id>"` | Override the product ID used by the tests |

Example: `gradlew.bat clean test --rerun "-Ptag=ui" "-Dheadless=true" "-Dbrowser=firefox"`

### Test inventory: 33 tests (16 API + 17 UI)

API tests (`@Tag("api")`, package `tests`):

| Class | Tests | User | Notes |
| --- | --- | --- | --- |
| `ProductApiTest` | 4 | - | List all products, get one by id, inventory of a product, mapping to the `Product` POJO |
| `AuthAndCartApiTest` | 9 | user2 | Login OK / wrong password (401), get user2 / unknown user (404), get cart, add item, unknown product (404), update quantity, unknown cart item (404) |
| `CartItemCrudApiTest` | 1 | user1 | Full CRUD on one cart item: create, read, update, read, delete, read, delete again -> 404 |
| `CheckoutE2EApiTest` | 2 | user3 | Cart -> order -> payment -> `PAID`, with stock and spending checked. Wrong amount -> 400 |

UI tests (`@Tag("ui")`, package `ui.tests`):

| Class | Tests |
| --- | --- |
| `SmokeUiTest` | 1 |
| `LoginUiTest` | 4 |
| `InventoryUiTest` | 3 |
| `ProductDetailsUiTest` | 1 |
| `CartUiTest` | 2 |
| `HeaderUiTest` | 1 |
| `CheckoutE2EUiTest` | 2 |
| `CheckoutValidationUiTest` | 3 (parameterized) |

## Configuration

All settings live in `src/test/resources`. Tests read them through `config/Config`, the single access point.

| File | Content |
| --- | --- |
| `config.properties` | Active environment (`env=dev`) |
| `env/dev.properties`, `env/qa.properties` | `baseUri`, timeouts, API user, `test.productId` |
| `ui.properties` | saucedemo base URL, browser, headless, explicit wait, saucedemo user |
| `junit-platform.properties` | Parallel execution settings |
| `logback-test.xml` | Logging configuration |

System properties override the files: `-DbaseUri`, `-Dbrowser`, `-Dheadless`, `-Denv`, `-Dtest.productId`. `build.gradle` forwards only these properties to the test JVM. The Gradle properties `-Ptag` (JUnit tag filter) and `-Pparallel` (parallel on/off) are read by `build.gradle`.

## Reports and logs

| Output | Location |
| --- | --- |
| Gradle HTML report | `build/reports/tests/test/index.html` |
| Allure raw results | `build/allure-results` |
| Allure report (open in browser) | `gradlew.bat allureServe` |
| Allure report (static) | `gradlew.bat allureReport` -> `build/reports/allure-report` |

- The Allure report shows the HTTP request and response of each API call (`AllureRestAssured` filter).
- When a UI test fails, `ScreenshotOnFailureExtension` attaches a screenshot to Allure.
- The console prints each test as PASSED / FAILED / SKIPPED, with the full exception on failure.
- `ApiLoggingFilter` and the tests log through SLF4J/Logback. `logback-test.xml` has one console appender:
  `com.testautomation` at INFO, libraries (HttpClient, Selenium...) at WARN. There is no log file.
  Gradle captures this output per test class: see the `<system-out>` section of
  `build/test-results/test/TEST-<class>.xml`, or the class page of `build/reports/tests/test/index.html`.
  In Jenkins, the same output is attached to the JUnit test results.
  "Standard output" tab. In Jenkins, the same output is in the JUnit test results of each test.
  Example (one UI test):
```text
INFO  c.t.ui.driver.DriverFactory - Starting chrome (headless=true)
INFO  c.t.utils.TestLoggingExtension - START HeaderUiTest > Logout from the menu goes back to the login page
INFO  c.t.ui.support.UiActions - Clicking By.id: react-burger-menu-btn
INFO  c.t.ui.support.UiActions - Clicking By.id: logout_sidebar_link
INFO  c.testautomation.ui.pages.LoginPage - Login page loaded
INFO  c.t.utils.TestLoggingExtension - END   HeaderUiTest > Logout from the menu goes back to the login page -> PASSED
```

## Project structure

```text
electronics-store-0.0.1-SNAPSHOT.jar   SUT (Spring Boot)
build.gradle                           Dependencies, tag/parallel switches, property forwarding
Jenkinsfile                            CI pipeline
docs/                                  test-plan.md, ai-usage.md, dom/ (saved HTML used for locators), images/
src/test/java/com/testautomation/
  config/Config                        Single access point to all settings
  helpers/                             RequestSpecFactory, ApiLoggingFilter, ApiResponseParser, TestDataFactory
  pojos/                               ApiResponse<T>, ErrorData, Product, auth/, cart/, order/, payment/
  services/                            BaseApiService, ProductService, AuthService, CartService, OrderService, PaymentService
  tests/                               API tests
  ui/                                  BaseUiTest, ScreenshotOnFailureExtension
    pages/                             Page Objects (BasePage, LoginPage, InventoryPage, ...)
    components/HeaderComponent         Header shared by pages (composition)
    support/UiActions                  Explicit waits, shared by pages and components
    driver/DriverFactory               chrome/firefox/edge, headless, one WebDriver per test
    tests/                             UI tests
  utils/TestLoggingExtension
src/test/resources/                    See Configuration
```

API layer:
- `RequestSpecFactory` builds the shared request specs and adds the `AllureRestAssured` and `ApiLoggingFilter` filters.
- `ApiResponseParser` uses Gson to parse responses into the generic `ApiResponse<T>` wrapper.
- Tests only call services and assert with AssertJ.

UI layer:
- Page Object Model in `ui/pages`.
- `HeaderComponent` is used by composition, not inheritance.
- All waits are explicit, in `UiActions`.

## CI with Jenkins

The setup uses Jenkins LTS running as a Windows service, with two tools configured: JDK `jdk21` and Allure `allure`.

### 1. Freestyle job `api-testing-freestyle`

- Checks out `master`.
- Runs the API tests against the JAR already running on port 8080 (start the SUT first).
- Build step (Windows batch):
  ```bat
  set JAVA_HOME=C:\Users\viall\.jdks\openjdk-21.0.2
  gradlew.bat clean test --rerun "-Ptag=api"
  ```
- Publishes JUnit and Allure results.

Screenshots: TODO (`docs/images/<J1 config screenshot>`, `docs/images/<J1 Allure screenshot>`).

### 2. Pipeline job `api-testing-pipeline`

Definition: `Jenkinsfile` at the repository root, run from SCM.

| Stage | What it does |
| --- | --- |
| Checkout | `checkout scm` |
| Start SUT | Stops a leftover SUT, then starts its own JAR on port 18080 in the background. The PID goes to `.ci/sut.pid` and the log to `.ci/sut.log` |
| Wait for SUT | Polls `/products` and `/auth/user/user3` until both return 200, for 60 s max |
| API tests | `clean test --rerun "-Ptag=api" "-DbaseUri=http://localhost:18080/api/api"` |
| UI tests | `test --rerun "-Ptag=ui" "-Dheadless=true" "-Pparallel=false"` |
| Post (always) | Stops the SUT, archives `.ci/*.log`, publishes JUnit and Allure |

Notes:
- A failure in the API stage marks the build FAILURE, but the UI stage still runs (`catchError`).
- Gradle deletes old `TEST-*.xml` files on each run. To keep both result sets, the XML of each stage is moved to `build/ci-results/junit/api` and `build/ci-results/junit/ui` before the next stage.
- Concurrent builds are disabled, because only one SUT can own port 18080. The build timeout is 30 minutes, and the last 20 builds are kept.
- Stopping the SUT only kills a `java.exe` whose command line contains the SUT JAR name.

Pipeline stages:

![Pipeline stages](docs/images/jenkins-pipeline-stages.png)

Build 3 (before the UI fixes) and build 4 (after, 33/33 passed):

![Build 3](docs/images/jenkins-pipeline-build3-before.png)
![Build 4](docs/images/jenkins-pipeline-build4-after.png)

## Troubleshooting

**Tests show `FROM-CACHE`, or 0 tests run.**
Add `--rerun`.

**`Connection refused` in the API tests.**
Check that the JAR is running and that `baseUri` points to the right port.

**404 on `/api/products`.**
The endpoint has two `/api` segments: `/api/api/products`.

**API tests fail after several runs.**
Restart the JAR. Carts, orders, stock and spending stay in memory until it restarts.

**Payment randomly returns 400 `PAYMENT_FAILED` "Payment gateway declined" (`retryAllowed: true`).**
The SUT simulates gateway declines on purpose. The E2E test retries up to 3 times, and only for this error.

**UI tests time out only in Jenkins.**
The Jenkins service runs Chrome as LocalSystem (Session 0, no GPU). When `BUILD_NUMBER` is set, `DriverFactory` adds `--no-sandbox --disable-gpu` and uses eager page load with a 30 s timeout. The UI stage also runs sequentially. `--no-sandbox` is acceptable here only because the target is saucedemo. The clean fix is to run the Jenkins service under a normal user.

**Port 18080 is busy in the pipeline.**
A crashed build left a SUT running. The Start SUT stage stops it if it is this project's JAR. If another process owns the port, the stage fails and prints that process's PID.

**API test fails once with 404 `USER_NOT_FOUND` for user3 right after the SUT starts.**
Seen once in Jenkins (build 3), not reproduced since. The Wait for SUT stage now also checks `/auth/user/user3`, but the root cause is unknown. Re-run the build; if it happens again, check `.ci/sut.log` in the build artifacts.

## Documentation

- [docs/test-plan.md](docs/test-plan.md): verified API behaviour
- [docs/ai-usage.md](docs/ai-usage.md): AI usage log
- [docs/starter-README.md](docs/starter-README.md): original starter instructions