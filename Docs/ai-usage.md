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