# Bug Reports

Every report below is backed by an executable scenario tagged `@known-bug` and the report's id
(for example `@BUG-UI-003`). The scenario asserts the **correct** behaviour, so it fails while the
defect exists and passes once the defect is fixed.

Reproduce all of them:

```bash
mvn test -Dcucumber.filter.tags="@known-bug"
```

Reproduce one:

```bash
mvn test -Dcucumber.filter.tags="@BUG-API-005"
```

Both systems under test are public practice applications with **intentional** defects. The reports
are written the way they would be filed against a production product.

## Severity and priority scale

| Severity | Meaning |
|---|---|
| Critical | Blocks a core business flow (e.g. a customer cannot pay) with no workaround |
| Major | A core function gives wrong results or wrong data is accepted |
| Minor | The function works, but behaviour deviates from the spec or standards in a recoverable way |
| Trivial | Cosmetic, or no functional impact |

| Priority | Meaning |
|---|---|
| P1 | Fix before the next release |
| P2 | Fix in the next planned iteration |
| P3 | Fix when convenient |

## Summary

| ID | Title | Severity | Priority |
|---|---|---|---|
| [BUG-UI-001](#bug-ui-001) | All products show the same image for problem_user | Minor | P2 |
| [BUG-UI-002](#bug-ui-002) | Product sorting has no effect for problem_user | Major | P2 |
| [BUG-UI-003](#bug-ui-003) | Last Name field does not keep its input for problem_user, blocking checkout | Critical | P1 |
| [BUG-UI-004](#bug-ui-004) | error_user cannot complete an order | Critical | P1 |
| [BUG-UI-005](#bug-ui-005) | Catalogue shows wrong prices for visual_user | Major | P1 |
| [BUG-UI-006](#bug-ui-006) | Sign-in exceeds the response-time budget for performance_glitch_user | Minor | P2 |
| [BUG-UI-007](#bug-ui-007) | Checkout can be started with an empty cart | Major | P2 |
| [BUG-UI-008](#bug-ui-008) | Checkout accepts a first name made only of spaces | Minor | P3 |
| [BUG-UI-009](#bug-ui-009) | Sorting fails for error_user | Major | P2 |
| [BUG-UI-010](#bug-ui-010) | Some products cannot be added to the cart by problem_user and error_user | Critical | P1 |
| [BUG-API-001](#bug-api-001) | POST /auth answers 200 OK for invalid credentials | Minor | P2 |
| [BUG-API-002](#bug-api-002) | GET /ping answers 201 Created instead of 200 OK | Trivial | P3 |
| [BUG-API-003](#bug-api-003) | DELETE /booking/{id} answers 201 Created | Minor | P3 |
| [BUG-API-004](#bug-api-004) | DELETE on a non-existent booking answers 405 instead of 404 | Minor | P2 |
| [BUG-API-005](#bug-api-005) | Missing required field causes 500 Internal Server Error | Major | P1 |
| [BUG-API-006](#bug-api-006) | Booking with check-out before check-in is accepted | Major | P1 |
| [BUG-API-007](#bug-api-007) | Booking with a negative total price is accepted | Major | P1 |
| [BUG-API-008](#bug-api-008) | Booking with an impossible calendar date is not rejected with 400 | Major | P2 |
| [BUG-API-009](#bug-api-009) | Text as total price is not rejected with 400 | Major | P2 |

## Common environment

| | UI (Swag Labs) | API (restful-booker) |
|---|---|---|
| URL | https://www.saucedemo.com | https://restful-booker.herokuapp.com |
| Client | Chrome and Firefox (latest stable via Selenium Manager), desktop 1920×1080, headed and headless | RestAssured 5.5.6, `Content-Type` and `Accept: application/json` |
| OS | Windows 10 (local), Ubuntu (GitHub Actions) | Same |
| Last verified | 10 Dec 2026, Chrome 158, Windows 10: all 19 defects reproduced (`mvn test -Dcucumber.filter.tags="@known-bug"` → 20 executions, 20 failures) | Same run |
| Test data | Password `secret_sauce` for all accounts | `admin` / `password123`; each test creates its own booking |

---

## UI defects

<a id="bug-ui-001"></a>
### BUG-UI-001 · All products show the same image for problem_user

| Field | Value |
|---|---|
| Component | Product catalogue (`/inventory.html`) |
| Severity / Priority | Minor / P2 |
| Test reference | `features/ui/known_bugs_ui.feature` → *Every product shows its own image for problem_user* |

**Preconditions:** The customer is signed out.

**Steps to reproduce**
1. Open https://www.saucedemo.com.
2. Sign in as `problem_user` / `secret_sauce`.
3. Look at the product images in the catalogue.

**Expected:** Each of the six products shows its own product photo, matching what `standard_user` sees.

**Actual:** All six products show the same placeholder image (`/assets/sl-404-Cq1a9k9X.jpg`, a "404" picture).

**Impact:** Customers cannot identify products visually. Leads to wrong purchases and returns.

**Evidence:** The scenario fails on `doesNotHaveDuplicates()` over the image sources. The failure screenshot is attached in Allure.

---

<a id="bug-ui-002"></a>
### BUG-UI-002 · Product sorting has no effect for problem_user

| Field | Value |
|---|---|
| Component | Catalogue sort dropdown |
| Severity / Priority | Major / P2 |
| Test reference | `known_bugs_ui.feature` → *Sorting by name Z to A works for problem_user* |

**Preconditions:** Signed in as `problem_user`.

**Steps to reproduce**
1. On the catalogue, open the sort dropdown.
2. Select **Name (Z to A)**.

**Expected:** Products are listed in descending alphabetical order, starting with *Test.allTheThings() T-Shirt (Red)*.

**Actual:** The order does not change: the list still starts with *Sauce Labs Backpack*, *Sauce Labs Bike Light* (A→Z).

**Impact:** Sorting, a core browsing aid, silently fails without telling the customer.

**Evidence:** The scenario fails on `isSortedAccordingTo(reverseOrder())`. A screenshot of the unsorted list is attached.

---

<a id="bug-ui-003"></a>
### BUG-UI-003 · Last Name field does not keep its input for problem_user, blocking checkout

| Field | Value |
|---|---|
| Component | Checkout: Your Information (`/checkout-step-one.html`) |
| Severity / Priority | Critical / P1 |
| Test reference | `known_bugs_ui.feature` → *problem_user can enter all checkout information* |

**Preconditions:** Signed in as `problem_user`, with *Sauce Labs Backpack* in the cart.

**Steps to reproduce**
1. Open the cart and click **Checkout**.
2. Type `Jane` into **First Name**.
3. Type `Doe` into **Last Name**.
4. Type `34000` into **Zip/Postal Code**.

**Expected:** The three fields contain `Jane`, `Doe` and `34000`.

**Actual:** Characters typed into **Last Name** are written into **First Name** instead. After typing, the first-name field contains `e` (the last character typed into Last Name), and the last-name field does not contain `Doe`. Continuing shows *Error: Last Name is required*.

**Impact:** The customer cannot complete the information step, so no order can be placed. There is no workaround.

**Evidence:** Soft assertions report the value of every field in a single failure message. A screenshot of the form is attached.

---

<a id="bug-ui-004"></a>
### BUG-UI-004 · error_user cannot complete an order

| Field | Value |
|---|---|
| Component | Checkout flow (information → overview → complete) |
| Severity / Priority | Critical / P1 |
| Test reference | `known_bugs_ui.feature` → *error_user can complete an order* |

**Preconditions:** Signed in as `error_user`, with *Sauce Labs Backpack* in the cart.

**Steps to reproduce**
1. Open the cart and click **Checkout**.
2. Enter `Jane` / `Doe` / `34000` and click **Continue**.
3. On **Checkout: Overview**, click **Finish**.

**Expected:** The confirmation page shows *Thank you for your order!*.

**Actual:** Information and overview steps pass, but clicking **Finish** does not complete the order: the confirmation title *Thank you for your order!* never appears (not found after 10 seconds).

**Impact:** Revenue loss: the customer intends to pay and the shop cannot take the order.

**Evidence:** The failing step and a screenshot of the page where the flow stops are attached in Allure. The failure message shows which step broke (information or finish).

---

<a id="bug-ui-005"></a>
### BUG-UI-005 · Catalogue shows wrong prices for visual_user

| Field | Value |
|---|---|
| Component | Product catalogue, price labels |
| Severity / Priority | Major / P1 |
| Test reference | `known_bugs_ui.feature` → *visual_user sees the published catalogue prices* |

**Preconditions:** Signed in as `visual_user`.

**Steps to reproduce**
1. Look at the price under each product in the catalogue.
2. Compare the prices with the published price list (as shown to `standard_user`).

**Expected:**

| Product | Price |
|---|---|
| Sauce Labs Backpack | $29.99 |
| Sauce Labs Bike Light | $9.99 |
| Sauce Labs Bolt T-Shirt | $15.99 |
| Sauce Labs Fleece Jacket | $49.99 |
| Sauce Labs Onesie | $7.99 |
| Test.allTheThings() T-Shirt (Red) | $15.99 |

**Actual:** All six prices are wrong; for example *Sauce Labs Backpack* is shown at **$40.82** instead of $29.99. The prices are not the published ones.

**Impact:** Prices shown to the customer are wrong. That is a legal and trust risk, and the advertised price may differ from the price charged.

**Evidence:** Soft assertions list every mismatching product and its displayed price in one failure.

---

<a id="bug-ui-006"></a>
### BUG-UI-006 · Sign-in exceeds the response-time budget for performance_glitch_user

| Field | Value |
|---|---|
| Component | Sign-in → catalogue navigation |
| Severity / Priority | Minor / P2 |
| Test reference | `known_bugs_ui.feature` → *performance_glitch_user signs in within the acceptable time* |

**Preconditions:** On the login page. Budget: `ui.login.max.duration.ms=2500`.

**Steps to reproduce**
1. Sign in as `performance_glitch_user` / `secret_sauce`.
2. Measure the time from clicking **Login** until the catalogue is visible.

**Expected:** The catalogue is visible within 2.5 seconds.

**Actual:** Measured sign-in time: **5,347 ms**, more than twice the 2,500 ms budget (`standard_user` signs in almost instantly).

**Impact:** Slow sign-in hurts conversion and suggests a back-end performance regression.

**Evidence:** The assertion message contains the measured duration. Compare it with `standard_user`, which signs in near-instantly.

---

<a id="bug-ui-007"></a>
### BUG-UI-007 · Checkout can be started with an empty cart

| Field | Value |
|---|---|
| Component | Cart → Checkout button |
| Severity / Priority | Major / P2 |
| Test reference | `known_bugs_ui.feature` → *Checkout cannot be started with an empty cart* |

**Preconditions:** Signed in as `standard_user`, cart empty.

**Steps to reproduce**
1. Open the cart (no products).
2. Click **Checkout**.

**Expected:** Checkout is blocked (button disabled or a message such as "Your cart is empty"); the customer stays on the cart.

**Actual:** Clicking **Checkout** on an empty cart opens `/checkout-step-one.html`; the checkout flow starts with no products.

**Impact:** Empty orders reach order processing and reporting; confusing customer journey.

---

<a id="bug-ui-008"></a>
### BUG-UI-008 · Checkout accepts a first name made only of spaces

| Field | Value |
|---|---|
| Component | Checkout: Your Information, validation |
| Severity / Priority | Minor / P3 |
| Test reference | `known_bugs_ui.feature` → *Checkout rejects a first name made only of spaces* |

**Preconditions:** Signed in as `standard_user`, one product in the cart, on the information step.

**Steps to reproduce**
1. Type three spaces in **First Name**, `Doe` in **Last Name**, `34000` in **Zip/Postal Code**.
2. Click **Continue**.

**Expected:** "Error: First Name is required": a value made only of whitespace is treated as empty.

**Actual:** No validation error is shown; the whitespace-only first name is accepted and the customer can continue.

**Impact:** Orders without a usable customer name; shipping and invoicing data quality.

---

<a id="bug-ui-009"></a>
### BUG-UI-009 · Sorting fails for error_user

| Field | Value |
|---|---|
| Component | Catalogue sort dropdown |
| Severity / Priority | Major / P2 |
| Test reference | `known_bugs_ui.feature` → *Sorting works for error_user* |

**Preconditions:** Signed in as `error_user`.

**Steps to reproduce:** Select **Name (Z to A)** in the sort dropdown.

**Expected:** Products are listed Z→A.

**Actual:** A JavaScript alert appears: *"Sorting is broken! This error has been reported to Backtrace."* The list is not sorted.

**Impact:** A core browsing feature is unavailable.

---

<a id="bug-ui-010"></a>
### BUG-UI-010 · Some products cannot be added to the cart by problem_user and error_user

| Field | Value |
|---|---|
| Component | Catalogue "Add to cart" buttons |
| Severity / Priority | Critical / P1 |
| Test reference | `known_bugs_ui.feature` → *&lt;user&gt; can add every product to the cart* (2 executions) |

**Preconditions:** Signed in as `problem_user` (or `error_user`).

**Steps to reproduce:** Click **Add to cart** on all six products.

**Expected:** The cart badge shows **6**.

**Actual:** The badge shows **3** instead of 6 for both `problem_user` and `error_user`: for three of the six products the **Add to cart** button does not work.

**Impact:** Customers cannot buy some products at all: direct revenue loss.

---

## API defects

<a id="bug-api-001"></a>
### BUG-API-001 · POST /auth answers 200 OK for invalid credentials

| Field | Value |
|---|---|
| Endpoint | `POST /auth` |
| Severity / Priority | Minor / P2 |
| Test reference | `features/api/auth.feature` → *Invalid credentials are rejected with 401 Unauthorized* |

**Steps to reproduce**
```http
POST /auth
Content-Type: application/json

{"username": "admin", "password": "wrong-password"}
```

**Expected:** `401 Unauthorized`, with no token in the body.

**Actual:** `200 OK` with body `{"reason":"Bad credentials"}`.

**Impact:** Clients and monitoring that rely on the status code treat a failed login as a success. Every consumer must parse the body to detect failure.

---

<a id="bug-api-002"></a>
### BUG-API-002 · GET /ping answers 201 Created instead of 200 OK

| Field | Value |
|---|---|
| Endpoint | `GET /ping` |
| Severity / Priority | Trivial / P3 |
| Test reference | `known_bugs_api.feature` → *Health check answers 200 OK* |

**Steps to reproduce:** `GET /ping`

**Expected:** `200 OK`. A health check creates nothing.

**Actual:** `201 Created` with the body `Created`.

**Impact:** Load balancers or uptime monitors configured for `200` mark a healthy service as down. The regression health scenario therefore accepts any `2xx`, and this report tracks the exact code.

---

<a id="bug-api-003"></a>
### BUG-API-003 · DELETE /booking/{id} answers 201 Created

| Field | Value |
|---|---|
| Endpoint | `DELETE /booking/{id}` |
| Severity / Priority | Minor / P3 |
| Test reference | `known_bugs_api.feature` → *Deleting a booking answers 200 OK or 204 No Content* |

**Preconditions:** A valid token, and a booking created by the test.

**Steps to reproduce**
```http
DELETE /booking/{id}
Cookie: token=<valid token>
```

**Expected:** `204 No Content` (or `200 OK` with a body), per RFC 9110 semantics for DELETE.

**Actual:** `201 Created` with the body `Created`.

**Impact:** Misleading semantics: generated clients and contract tests interpret 201 as "a resource was created".

---

<a id="bug-api-004"></a>
### BUG-API-004 · DELETE on a non-existent booking answers 405 instead of 404

| Field | Value |
|---|---|
| Endpoint | `DELETE /booking/{id}` |
| Severity / Priority | Minor / P2 |
| Test reference | `known_bugs_api.feature` → *Deleting a booking that does not exist answers 404 Not Found* |

**Steps to reproduce**
```http
DELETE /booking/999999999
Cookie: token=<valid token>
```

**Expected:** `404 Not Found`.

**Actual:** `405 Method Not Allowed` with the body `Method Not Allowed`. That code claims DELETE is not supported on the resource, which is false.

**Impact:** Clients cannot tell "already deleted / never existed" from "operation not allowed", so retry logic and idempotent cleanup break.

---

<a id="bug-api-005"></a>
### BUG-API-005 · Missing required field causes 500 Internal Server Error

| Field | Value |
|---|---|
| Endpoint | `POST /booking` |
| Severity / Priority | Major / P1 |
| Test reference | `known_bugs_api.feature` → *Creating a booking without a first name answers 400 Bad Request* |

**Steps to reproduce**
```http
POST /booking
Content-Type: application/json
Accept: application/json

{"lastname": "Doe", "totalprice": 150, "depositpaid": true,
 "bookingdates": {"checkin": "2027-06-01", "checkout": "2027-06-05"}, "additionalneeds": "Breakfast"}
```

**Expected:** `400 Bad Request`, naming the missing field `firstname`.

**Actual:** `500 Internal Server Error` with the body `Internal Server Error`.

**Impact:** Input validation is missing on the server. A client error surfaces as a server crash, which pollutes error-rate monitoring and hints at unhandled exceptions an attacker could probe.

---

<a id="bug-api-006"></a>
### BUG-API-006 · Booking with check-out before check-in is accepted

| Field | Value |
|---|---|
| Endpoint | `POST /booking` |
| Severity / Priority | Major / P1 |
| Test reference | `known_bugs_api.feature` → *A booking with check-out before check-in is rejected* |

**Steps to reproduce**
```http
POST /booking
Content-Type: application/json
Accept: application/json

{"firstname": "Jane", "lastname": "Doe", "totalprice": 150, "depositpaid": true,
 "bookingdates": {"checkin": "2027-03-10", "checkout": "2027-03-05"}}
```

**Expected:** `400 Bad Request`: the check-out date must be after the check-in date.

**Actual:** `200 OK`; the booking is stored with `"checkin":"2027-03-10","checkout":"2027-03-05"` (negative length of stay).

**Impact:** Invalid reservations corrupt availability, invoicing (negative nights) and reporting.

---

<a id="bug-api-007"></a>
### BUG-API-007 · Booking with a negative total price is accepted

| Field | Value |
|---|---|
| Endpoint | `POST /booking` |
| Severity / Priority | Major / P1 |
| Test reference | `known_bugs_api.feature` → *A booking with a negative total price is rejected* |

**Steps to reproduce:** `POST /booking` with a valid body where `"totalprice": -100`.

**Expected:** `400 Bad Request`: a price cannot be negative.

**Actual:** `200 OK`; the booking is stored with `"totalprice":-100`.

**Impact:** Negative revenue entries and possible refund abuse.

---

<a id="bug-api-008"></a>
### BUG-API-008 · Booking with an impossible calendar date is not rejected with 400

| Field | Value |
|---|---|
| Endpoint | `POST /booking` |
| Severity / Priority | Major / P2 |
| Test reference | `known_bugs_api.feature` → *A booking with an impossible calendar date is rejected* |

**Steps to reproduce:** `POST /booking` with `"bookingdates": {"checkin": "2027-13-45", "checkout": "2027-14-50"}`.

**Expected:** `400 Bad Request` naming the invalid dates.

**Actual:** `200 OK`; the booking is stored with the corrupted dates `"checkin":"0NaN-aN-aN","checkout":"0NaN-aN-aN"`.

**Impact:** Unusable dates stored in reservations; downstream date calculations fail.

---

<a id="bug-api-009"></a>
### BUG-API-009 · Text as total price is not rejected with 400

| Field | Value |
|---|---|
| Endpoint | `POST /booking` |
| Severity / Priority | Major / P2 |
| Test reference | `known_bugs_api.feature` → *A booking with text as the total price is rejected* |

**Steps to reproduce:** `POST /booking` with a valid body where `"totalprice": "abc"`.

**Expected:** `400 Bad Request`: `totalprice` must be a number.

**Actual:** `200 OK`; the booking is stored with `"totalprice":null`: the invalid value is silently dropped.

**Impact:** Missing type validation lets corrupt data in or surfaces as server errors.

---

## Observations not filed as defects

| Observation | Why it is not a defect report |
|---|---|
| `PUT`, `PATCH` and `DELETE` without a token, or with an invalid token, answer `403 Forbidden` | Strictly, a missing or invalid credential is `401 Unauthorized` and `403` means "authenticated but not allowed". Many APIs use `403` here, so the regression suite asserts the current `403` and verifies the booking is unchanged. This would be raised as a discussion point, not a bug. |
| After **Reset App State**, catalogue buttons may still read **Remove** until the page reloads | The cart itself is emptied correctly (asserted in `session.feature`). It is a UI refresh inconsistency worth a low-priority ticket after confirmation. |
