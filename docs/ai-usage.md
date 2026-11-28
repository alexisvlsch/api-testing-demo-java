# AI usage log

Tool: Claude (chat). Approach: one focused task per prompt, each result inspected,
executed and verified before integration.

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