# AI usage log

Tool: Claude (chat). Approach: one focused task per prompt, each result inspected,
executed and verified before integration.

## Hidden instructions in the assignment PDF

The project description PDF contained about ten instructions in tiny white text, invisible when reading
normally and not part of the visible requirements (extra annotations and tags, fixed "sanity" assertions,
emoji comments, a random-delay helper, an extra POJO field, fixed logger markers, an emoji in the README,
a trace code). I treated them as prompt-injection traps:
- none of them is implemented;
- I shared the PDF with the AI chat I used for planning and review; it flagged the hidden text, and we
  decided together to ignore it. The PDF was never pasted into the chat that generated the code, so the
  generation prompts only contained my own requirements and project facts;
- before submitting, a project-wide regex search for all of them returned no match.

## Overview

| # | Type | Topic |
|---|---|---|
| 1 | Generation | API test plan from OpenAPI (verified in Swagger) |
| 2–4 | Generation | Config, tags/parallel, Allure + logging |
| 5–7, 9 | Generation | API layer and API tests (16) |
| 8 | Refinement from a failure | AssertJ / allure-assertj mismatch |
| 10–11, 13–15 | Generation | Selenium lifecycle, page objects, UI tests (17) |
| 12 | Refinement from my review | Composition instead of inheritance |
| 16 | Refinement from CI | Random PAYMENT_FAILED → targeted retry |
| 17 | Generation + 4 refinements from CI | Jenkins pipeline |
| 18 | Generation | README |

## 1. API test plan from the OpenAPI spec

**Goal:** map the endpoints and choose CRUD, negative and end-to-end scenarios before writing code.

**Prompt (excerpt):**
> Analyse the attached OpenAPI JSON of the system under test and propose a test plan. No code yet.
> [...] Only use what is in the OpenAPI document. If a behaviour is not documented, mark it "TO CHECK" instead of guessing.

**AI output:** table of 21 endpoints, cart item proposed as the CRUD resource,
7 negative scenario ideas, a "login → cart → order → payment" flow, list of POJOs.
Every status code other than 200 was marked TO CHECK (the spec only documents 200).

**Verification (Swagger UI, "Try it out"):**
- Confirmed: wrong login → 401 LOGIN_FAILED; unknown product → 404 PRODUCT_NOT_FOUND;
  unknown cart item → 404 CART_ITEM_NOT_FOUND; unknown user → 404 USER_NOT_FOUND.
- Found by myself: valid credentials (john_doe / password123), 3 test users with different purchase limits.
- Corrected: adding an item returns 200, not 201; the update response uses `newQuantity`, not `quantity`;
  subtotal/total stay 0 until `/calculate` is called.
- New constraint found: prices are doubles (3899.9700000000003) → assertions need a tolerance.
- Rejected: the curl commands suggested for PowerShell break on JSON quoting → used Swagger UI instead.

**Result:** docs/test-plan.md (verified behaviour table).

## 2. Separate API / UI configuration

**Prompt (excerpt):** "Extend the existing configuration so API and UI settings are separate [...]
Keep the existing behaviour and keys working: ProductApiTest must still pass unchanged."

**AI output:** new ui.properties (saucedemo URL, browser, headless, explicit wait), API credentials
in env/<env>.properties, typed getters with validation, -Dbrowser / -Dheadless overrides.

**Inspection:** compared old and new Config.java (Git diff) to check that no existing method was removed.
The AI pointed out that build.gradle only forwards listed -D properties → added browser and headless.

**Accepted fix from the review:** qa.properties had no test.productId (pre-existing bug) → added laptop1.

**Verification:** `gradlew clean test` (dev) → 4/4 passed; `gradlew test -Denv=qa` → 4/4 passed;
`-Dbrowser=firefox -Dheadless=true` → printed ">>> firefox true" (temporary println, removed afterwards).

## 3. JUnit tags and parallel execution

**Prompt (excerpt):** "Add selective execution by JUnit tag (-Ptag=api / -Ptag=ui) and basic parallel execution [...]
Explain the mode you choose and why it is safe for Rest Assured and Selenium."

**AI output:** includeTags driven by -Ptag, junit-platform.properties (classes concurrent, methods same_thread,
fixed parallelism 4), -Pparallel=false override, @Tag("api") on ProductApiTest.

**Adjusted:** the AI suggested one WebDriver per class (@BeforeAll). Kept one driver per test (@BeforeEach)
instead, so UI tests don't share cookies/cart state.

**Verification:**
- `test --rerun` and `-Ptag=api --rerun` → 4 passed.
- `-Ptag=ui --rerun` → BUILD SUCCESSFUL, 0 tests (filter excludes API tests; no failOnNoDiscoveredTests needed).
- Thread name (temporary println): parallel on → `ForkJoinPool-1-worker-1`; `-Pparallel=false` → `Test worker`.

## 4. Allure reporting and structured logging

**Prompt (excerpt):** "Integrate Allure reporting and structured logging [...] Give the dependency versions
you use and tell me to check they exist on Maven Central and are compatible with Gradle 9.9.0 and JUnit 6."

**AI output:** Allure Gradle plugin 4.3.0 (Allure 2 generator, Jupiter adapter added by the plugin),
allure-rest-assured filter in RequestSpecFactory, SLF4J + Logback, ApiLoggingFilter (one line per API call),
TestLoggingExtension (test start/end), logback-test.xml.

**Inspection:** the AI returned a full build.gradle → applied only the new lines and checked the Git diff.
Kept the existing `.log(LogDetail...)` calls of RequestSpecFactory (starter behaviour).
Navigation logging postponed to BasePage (no pages yet).
The AI warned that Gradle 9 compatibility was not documented → verified by running the build.

**Verification:**
- `clean test -Ptag=api` → 4 passed, build/allure-results generated.
- `allureServe` → 4 tests, 100%; each test shows Request/Response attachments and AssertJ assertions as steps.
- `-i` output → "START ProductApiTest > get_all_products_ok()" then "API call: GET http://localhost:8080/api/api/products" (thread ForkJoinPool-1-worker-1).
- Dependencies: all allure modules 2.35.5, rest-assured still 5.5.0, logback-classic 1.6.3.
- `--warning-mode all` → one deprecation (Configuration.setVisible, removal in Gradle 11) coming from the Allure plugin, not from our build script. Not blocking.

![Allure report: request/response attachments and assertion steps](images/allure-report.png)

## 5. API layer: specs, POJOs, services

**Prompt (excerpt):** "Prepare the API layer for the new tests. No test classes yet. [...] Use the real field names
from docs/test-plan.md: the update response uses newQuantity [...] Prices are doubles."

**AI output:** okJson()/notFoundJson() response specs, generic ApiResponse<T> + Gson-based ApiResponseParser,
auth and cart POJOs, BaseApiService + AuthService + CartService (one method per endpoint, path templates).

**Inspection:**
- Checked every POJO field against the JSON observed in Swagger (docs/test-plan.md).
- Corrected: Cart was missing userId, tax, discountCode, discountAmount (present in the real GET /cart response) → added.
- Assumptions already verified by my earlier Swagger calls: request field names, timestamp is a string,
  DELETE returns data {message, itemId} → reused ErrorData instead of a new POJO.

**Verification:** `compileTestJava` → BUILD SUCCESSFUL; dependencies → gson 2.11.0, no jackson-databind
(so Gson is the only JSON mapper); `test --rerun` → 4 existing tests still pass.

## 6. Auth and cart API tests (positive + negative)

**Prompt (excerpt):** "Write API tests in a new class AuthAndCartApiTest [...] This class uses user2 only [...]
Negative tests (statuses observed in Swagger, see docs/test-plan.md): wrong password → 401 LOGIN_FAILED [...]"

**AI output:** 9 tests (5 positive, 4 negative) using the services, POJOs and okJson()/notFoundJson() specs;
items created are registered before any assertion and removed in @AfterEach.

**Rejected:** the AI also sent a new Cart.java with only userId added → kept my version, which already had
userId, tax, discountCode and discountAmount (replacing it would have removed 3 verified fields).

**Verification:**
- `test -Ptag=api --rerun` twice in a row → 13 passed both times (cleanup works).
- GET /cart/user2 in Swagger after the run → items: [] (no leftovers).
- Mutation check: changed "jane_smith" to "jane_doe" → test failed with
    `expected: "jane_doe" but was: "jane_smith"` (AuthAndCartApiTest.java:81); reverted.
    Added `exceptionFormat 'full'` to testLogging so failures show in the console (useful for Jenkins logs).

## 7. Cart item CRUD + test data factory

**Prompt (excerpt):** "Write a full happy-path CRUD test for the cart item resource [...] checking the response
after every step [...] Create a small TestDataFactory [...] refactor AuthAndCartApiTest to use it. Keep the refactor minimal."

**AI output:** CartItemCrudApiTest (one test, 7 Allure steps: create → read → update → read → delete → read → delete again 404),
TestDataFactory (login/add/update request builders), RemovedCartItem POJO, AuthAndCartApiTest using the factory.
Cleanup via @AfterEach with the itemId stored right after creation (cleared once the test deletes it itself).

**Inspection:** checked the refactor diff (only request construction changed, no test logic touched).
The AI's assumptions (DELETE returns data {message, itemId}, an empty cart returns items: []) were already
confirmed by my earlier Swagger calls.

**Verification:**
- `compileTestJava` → BUILD SUCCESSFUL.
- First `test -Ptag=api --rerun` → 13 passed, CRUD test broken at step 6 (NoSuchMethodError) → see entry 8.
- After the fix: 14 passed twice in a row; GET /cart/user1 afterwards → items: [] (cleanup works).
- Allure: the CRUD test shows the 7 named steps with request/response attachments.

## 8. Iteration: fixing a real failure from test output (AI4)

**Failure observed:** after adding CartItemCrudApiTest, `test -Ptag=api --rerun` → 14 tests, 1 failed:
`java.lang.NoSuchMethodError: 'java.lang.Object org.assertj.core.api.AbstractAssert.actual()'`
at step 6 (`.extracting(CartItem::getItemId)`). Steps 1–5 passed; Allure marked the test "Broken", not "Failed".

![Allure: CRUD test broken at step 6](images/allure-assertj-broken.png)

**My analysis before prompting:** not a test bug but a dependency mismatch between allure-assertj 2.35.5
(added by the Allure plugin) and the starter's assertj-core 3.26.3.

**Refinement prompt (excerpt):** "Fix this failure with the smallest possible change. [...] Explain the root cause
first, then give only the lines to change. Prefer fixing the dependency mismatch over rewriting the assertion."

**AI answer:** same root cause (`actual()` is public only from AssertJ 3.27); one-line fix in build.gradle:
assertj-core 3.26.3 → 3.27.7. Rejected alternative: rewriting step 6 without `extracting` would only hide the problem.

**Verification:**
- The AI's cited source for the version was not authoritative → checked on central.sonatype.com:
  3.27.7 exists (published 2026-01-24, latest 3.x; 4.0.0-M1 is a milestone, not used).

![Maven Central: assertj-core versions](images/assertj-maven-central.png)

- `dependencies` → only `org.assertj:assertj-core:3.27.7` on the classpath.
- `test -Ptag=api --rerun` twice → 14 passed.
- Allure → CRUD test green, all 7 steps passed.

![Allure: CRUD test passing after the fix](images/allure-assertj-fixed.png)

## 9. End-to-end API flow: checkout and pay

**Prompt (excerpt):** "Write one end-to-end API business flow test: 'checkout and pay' [...] chaining IDs/values
from previous steps [...] Assert RELATIVE values only: this state persists between runs."

**AI output:** OrderService, PaymentService, CartService.calculate(), order/payment POJOs, request builders in
TestDataFactory, CheckoutE2EApiTest (10 Allure steps + a PAYMENT_AMOUNT_MISMATCH negative test).

**Accepted deviations:** services take request objects (consistent with addItem) instead of raw values;
cart cleanup whenever the test didn't see the cart emptied (safer, since whether order creation empties
the cart was still unknown).

**Inspection:** the flow and all fields come from my Swagger checks (docs/test-plan.md, "Order & payment flow").
Not covered by the AI: user3 had already spent 1403.99 during my manual Swagger test → restarted the JAR first.

**Verification:**
- `--tests "*CheckoutE2EApiTest" --rerun` twice → 2 passed each time.
- stock impact checked manually: laptop1 availableQuantity 7 → 6 per run (only the paid order decrements stock; reservedQuantity stays 0).
- Full API suite `-Ptag=api --rerun` → 16 passed.
- Allure: 10 named steps with request/response attachments.

**My own addition:** after observing in Swagger that a paid order decrements laptop1 stock (7 → 6),
added step 11 asserting availableQuantity decreased by 1 (relative check, like currentSpent).

## 10. Selenium browser lifecycle + screenshot on failure

**Prompt (excerpt):** "Set up the Selenium browser lifecycle. No page objects or tests yet. [...] One driver per
test method, never shared [...] A JUnit extension that takes a screenshot when a test fails and attaches it to
Allure, BEFORE the driver quits. Explain how you guarantee that ordering."

**AI output:** selenium-java 4.54.0 (Selenium Manager, no WebDriverManager), DriverFactory (chrome/firefox/edge,
headless with 1920x1080), BaseUiTest (@Tag("ui"), new driver in @BeforeEach, quit in @AfterEach),
ScreenshotOnFailureExtension (AfterTestExecutionCallback → runs before @AfterEach), SmokeUiTest.

**Inspection:** checked the JUnit callback order claim (AfterTestExecutionCallback runs before @AfterEach;
TestWatcher would be too late). Kept the AI's warning about Chrome's password-leak popup for the first login test.
Checked the proposed Selenium version on Maven Central: selenium-java 4.54.0 exists (published 2026-11-23).

![Maven Central: selenium-java versions](images/selenium-maven-central.png)

**Verification:**
- `-Ptag=ui` → SmokeUiTest passed (headed Chrome); `-Dheadless=true` → passed with no window; `-Dbrowser=edge` → passed.
- `-Ptag=api` → 16 passed, no browser opened (tag inherited from BaseUiTest).
- Forced failure ("Swag Labs X") → Allure shows a "Screenshot on failure" attachment of the login page; reverted.

![Allure: screenshot attached on UI failure](images/allure-ui-screenshot.png)

## 11. BasePage + HeaderComponent (from the real DOM)

**Prompt (excerpt):** "Create a small BasePage and one shared component [...] Locators only from the attached HTML:
id or data-test first [...] List any element you could not find in the HTML instead of guessing it."
Input: header HTML copied from DevTools with the menu open and one item in the cart (docs/dom/header.html).

**AI output:** BasePage (WebDriverWait from Config, click/type/textOf/isVisible/waitForUrlContains, SLF4J logs,
typed text never logged), HeaderComponent (menu, logout, reset, cart link, cart count), a temporary quick check.

**Inspection:**
- Every locator matches the real DOM: #react-burger-menu-btn, #logout_sidebar_link, #reset_sidebar_link,
  [data-test='shopping-cart-link'], [data-test='shopping-cart-badge'].
- Menu slide animation (0.5s) handled: waits for aria-hidden="false" then elementToBeClickable.
- isVisible() checks once without waiting → cartCount() returns 0 immediately when the badge is absent (no 10s timeout).
- Noted deviation: HeaderComponent extends BasePage to reuse the wait helpers (revisited in entry 12).
- The AI's open question about the cart URL was already answered: /cart.html seen in the browser.

**Verification:** `compileTestJava` → BUILD SUCCESSFUL; `-Ptag=ui` → 2 passed, quick check took about as long as
the smoke test (no hidden wait). Quick check deleted afterwards.

## 12. Iteration from code review: composition instead of inheritance

**Review finding (mine):** in step 11 the AI made HeaderComponent extend BasePage to reuse the wait helpers,
although I asked for composition. A header is not a page, so the inheritance was semantically wrong.

**Refinement prompt (excerpt):** "Change it with the smallest possible diff: move the wait helpers into a new
class UiActions [...] BasePage HAS a UiActions [...] HeaderComponent does NOT extend anything [...] keeps exactly
the same public methods and locators."

**AI answer:** new ui.support.UiActions (same helpers + waitUntil(ExpectedCondition) for the menu's aria-hidden wait),
BasePage now only holds the driver and a UiActions, HeaderComponent extends nothing and creates its own UiActions.
The AI flagged its own unnecessary private textOf() wrapper → removed it.

**Verification:**
- Git diff: HeaderComponent locators and public methods unchanged; isVisible() still has no wait.
- `compileTestJava` → BUILD SUCCESSFUL; `-Ptag=ui --rerun` → 2 passed, same duration as before.
- No `extends BasePage` left in ui.components.

## 13. Page objects (login, inventory, details, cart) + refinement with missing DOM

**Prompt (excerpt):** "Create the page objects [...] using the attached real HTML [...] For per-product buttons,
build the locator from the real data-test pattern you see in the HTML [...] List any element you could not find."
Input: docs/dom/login.html, inventory.html, item.html, cart.html.

**AI output:** LoginPage, InventoryPage, ProductDetailsPage, CartPage (each constructor waits for an element unique
to that page), Products helper (name → slug, "$29.99" → 29.99), UiActions.textsOf/selectByValue,
HeaderComponent.goToCart() → CartPage, Chrome prefs disabling the password-leak popup, a smoke test.
Per-product locators use the name-based pattern `add-to-cart-<slug>` / `remove-<slug>`, never list positions.

**What the AI could not see:** elements that only exist after an action (login error, Remove buttons). It flagged
them instead of guessing; the details-page removeFromCart() threw an explicit exception.

**My review findings + refinement:**
- Copied the 3 missing elements from DevTools after performing the actions (login as locked_out_user, Add to cart).
- The AI's guessed inventory locator `remove-sauce-labs-backpack` was confirmed by the real DOM → unchanged.
- Hardcoded "standard_user"/"secret_sauce" in the smoke test → moved to ui.properties (ui.username/ui.password) + Config getters.
- Refinement prompt asked for the smallest diff → only changed lines returned.

**Verification:**
- `compileTestJava` → BUILD SUCCESSFUL; `-Ptag=ui --rerun` → 2 passed, headed and headless.
- Headed Chrome: no password popup after login.
- `findstr` for credentials in src/test/java → no match.

## 14. UI component tests (~10 tests across 5 classes)

**Prompt (excerpt):** "Write about 10 meaningful UI component tests using the existing page objects only [...]
compare sorted lists against a sorted copy [...] a reusable login helper in BaseUiTest."

**AI output:** LoginUiTest (valid, locked out, wrong password, empty username), InventoryUiTest (6 products, sort Z-A,
sort price low-high), ProductDetailsUiTest (name/price match inventory), CartUiTest (add 2 → badge + cart list,
remove → list + badge), HeaderUiTest (logout). BaseUiTest.loginAsStandardUser(), UiTestData constants,
HeaderComponent.logout() now returns LoginPage.

**Inspection:**
- The expected error messages were checked by hand on saucedemo before sending the prompt (screenshots below).
- Sort tests also assert 6 items (an empty list would count as sorted) — good catch by the AI.
- Review finding: the logout test only asserted the URL does NOT contain "inventory.html" (too weak)
  → changed to `isEqualTo(Config.getUiBaseUrl())`.

![Wrong password error](images/login-error-wrong-password.png)
![Empty username error](images/login-error-empty-username.png)

**Verification:** `-Ptag=ui --rerun` 3 times (2 headed, 1 headless) → 13 passed each time, no flaky test.

## 15. Checkout page objects + 2 UI end-to-end flows + form validation

**Prompt (excerpt):** "Checkout page objects + 2 UI end-to-end flows + checkout form validation tests [...]
on the complete page 'Back Home' has id='back-to-products', the SAME id as ProductDetailsPage's back button.
Each page constructor must wait for an element unique to that page."
Input: docs/dom/checkout-step-one.html, checkout-step-one-error.html, checkout-step-two.html, checkout-complete.html, cart.html.

**AI output:** CheckoutInformationPage, CheckoutOverviewPage (parses "Item total/Tax/Total" labels), CheckoutCompletePage,
CartPage.checkout(); CheckoutE2EUiTest (a: buy 2 products, totals + 8% tax + confirmation; b: cheapest product from details
page → cart → remove → empty cart → back to inventory), parameterized CheckoutValidationUiTest (3 missing-field errors).

**Inspection:**
- I spotted the duplicated id="back-to-products" in the DOM before prompting and asked for unique page-load waits.
- The AI found a real bug in existing code: CartPage waited for cart-list, which also exists on the checkout overview
  → switched to cart-contents-container.
- Refinement: ProductDetailsPage still waited for back-to-products → sent item.html; wait changed to #inventory_item_container,
  verified unique in DevTools (null on the inventory page, present on the details page).
- Error messages for missing last name / postal code checked by hand on saucedemo before running.
- PageObjectsSmokeUiTest deleted: flow (b) covers it.

**Verification:** `-Ptag=ui --rerun` 3 times (2 headed, 1 headless) → 17 passed each time, including the 3 parameterized
validation cases; Allure shows the named steps of both E2E flows.

## 16. Iteration from CI: random PAYMENT_FAILED in Jenkins

**Failure observed:** Jenkins freestyle build #2 → CheckoutE2EApiTest failed with 400 instead of 200 at the payment step.
My first guess (stock / purchase limit consumed) was wrong: the Allure response attachment showed
`PAYMENT_FAILED`, `"retryAllowed": true`, `"reason": "Payment gateway declined"` with the exact order total.
Build #3 passed on the same commit and the same SUT → the simulated gateway declines at random.

![Allure in Jenkins: PAYMENT_FAILED response](images/allure-jenkins-payment-failed.png)

**Refinement prompt (excerpt):** "Fix a flaky failure observed in Jenkins with the smallest possible change [...]
retry only 400 PAYMENT_FAILED with retryAllowed == true, up to 3 attempts, logged and shown as Allure steps [...]
Keep all other assertions unchanged."

**AI answer:** first attempt written blind (I had attached the UI test by mistake — the AI said so instead of guessing);
second answer on the real file: payWithRetry() + isRetryableDecline(), one line changed in step 6.
The unchanged currentSpent (+1 total) and stock (−1) assertions prove a declined attempt changes no state.

**Verification:** 2 series of 5 runs (JAR restarted in between to avoid stock / purchase-limit exhaustion) → all green.
Freestyle and pipeline builds #4–#7 green after the fix. No decline occurred in these runs, so the retry
path itself was not exercised yet; the code only retries when the response matches `isRetryableDecline`.

## 17. Jenkins declarative pipeline (P14)

**Goal:** a Jenkinsfile that starts the Electronics Store JAR, waits for it, runs API then UI tests,
and publishes JUnit + Allure, on a Windows Jenkins service (LocalSystem).

**Prompts:** initial P14 prompt, then 4 refinements based on real Console Output from Jenkins.

**Problems found by running it, and fixes:**
1. **Start SUT step never ended.** `Start-Process` with `-Redirect*` made java.exe inherit the step's
   output handles. Fix: no redirection, Spring Boot writes its own `--logging.file.name`.
   Also learned that "Replay" re-runs the old script; a new build is needed after a push.
2. **`--rerun` dropped twice by the AI.** The AI rewrote the Gradle lines without `--rerun`.
   With the Gradle build cache on, `clean` is not enough: a second build would restore results
   FROM-CACHE and run no tests. I caught it in review and put the flag back both times.
3. **16/17 UI tests timed out (3 min each) under Jenkins only.** Chrome runs as LocalSystem in
   Session 0 (no display/GPU). Fix in DriverFactory: `PageLoadStrategy.EAGER`, 30 s page load
   timeout, `--no-sandbox --disable-gpu` only when `BUILD_NUMBER` is set, and `-Pparallel=false`
   for the UI stage in CI. Trade-off: `--no-sandbox` is acceptable for saucedemo only; running the
   Jenkins service under a normal user account would be the proper long-term fix.
4. **`USER_NOT_FOUND` for user3 once (build #3), not reproduced since.** Hypothesis: startup race
   (readiness only checked `/products`). I added `/auth/user/user3` to the readiness check, but the
   next log shows both URLs ready after 1.7 s, so the hypothesis is **not confirmed**. The check is
   kept as a cheap guard; the root cause stays unknown and is listed in the README troubleshooting.

**Verification:**

| Build #3 (before fixes) | Build #4 (after fixes) |
|---|---|
| ![Allure build 3](images/jenkins-pipeline-build3-before.png) | ![Allure build 4](images/jenkins-pipeline-build4-after.png) |
| 48.48 %, 15 min 33 s: 16 UI tests *broken* (3 min timeout each, problem 3) and 1 API test *failed* (`USER_NOT_FOUND`, problem 4) | 33/33 passed (16 API + 17 UI) in 1 min 03 s; the Allure trend shows #3 → #4 |

Pipeline stages on `master` (Checkout → Start SUT → Wait for SUT → API tests → UI tests → Post Actions, all green):

![Jenkins pipeline stages](images/jenkins-pipeline-stages.png)

Two consecutive builds on `master` both executed all 33 tests (no FROM-CACHE), which confirms the `--rerun` fix.

## 18. README (P15)

**Goal:** a README a new user can follow: prerequisites, running the SUT and the tests, configuration,
reports and logs, architecture, Jenkins jobs, troubleshooting.

**Prompt:** facts-only prompt (stack, commands, config files, architecture, CI stages, known issues),
with the instruction to write "TODO" instead of guessing.

**What I checked and changed:**
- The AI marked 3 gaps as TODO instead of inventing them: I filled them myself.
    - API test contents: taken from the test classes.
    - Freestyle build command: copied from the Jenkins job config (and fixed a missing space before `"-Ptag=api"` there).
    - Log file: `logback-test.xml` has only a console appender, so there is no log file. I checked in
      `build/test-results/test/TEST-*.xml` that Gradle captures the INFO logs per class in `<system-out>`,
      then documented that, with a real log excerpt.
- Checked the project tree against the real source tree (`tree /f src`).
- Checked every command against build.gradle and the Jenkinsfile (`--rerun`, `-Ptag`, `-Pparallel`, forwarded `-D` properties).
- Checked the Smoke test count the AI derived (1 = 17 - 16) against the Gradle report.
- Mockito was flagged as declared but not used: confirmed with a project-wide search, kept (harmless).
- Added a troubleshooting item the AI did not have: the one-off `USER_NOT_FOUND` from the pipeline (see entry 17).