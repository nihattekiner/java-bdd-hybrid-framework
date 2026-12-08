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
| [BUG-API-001](#bug-api-001) | POST /auth answers 200 OK for invalid credentials | Minor | P2 |
| [BUG-API-002](#bug-api-002) | GET /ping answers 201 Created instead of 200 OK | Trivial | P3 |
| [BUG-API-003](#bug-api-003) | DELETE /booking/{id} answers 201 Created | Minor | P3 |
| [BUG-API-004](#bug-api-004) | DELETE on a non-existent booking answers 405 instead of 404 | Minor | P2 |
| [BUG-API-005](#bug-api-005) | Missing required field causes 500 Internal Server Error | Major | P1 |
| [BUG-API-006](#bug-api-006) | Booking with check-out before check-in is accepted | Major | P1 |

## Common environment

| | UI (Swag Labs) | API (restful-booker) |
|---|---|---|
| URL | https://www.saucedemo.com | https://restful-booker.herokuapp.com |
| Client | Chrome and Firefox (latest stable via Selenium Manager), desktop 1920×1080, headed and headless | RestAssured 5.5, `Content-Type` and `Accept: application/json` |
| OS | Windows 11 (local), Ubuntu (GitHub Actions) | Same |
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

**Actual:** Every product card shows the same image, so the image `src` is identical for all six products.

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

**Actual:** The product order does not change from the default A→Z.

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

**Actual:** The **Last Name** field does not hold the typed value. Keystrokes are not kept in that field, and the first-name field is affected instead. Continuing shows *Error: Last Name is required*.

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

**Actual:** The order is not completed. The customer stays in the checkout flow and no confirmation is shown.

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

**Actual:** One or more catalogue prices differ from the published price list.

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

**Actual:** The catalogue takes several seconds to appear, well beyond the budget. The measured value is in the assertion message.

**Impact:** Slow sign-in hurts conversion and suggests a back-end performance regression.

**Evidence:** The assertion message contains the measured duration. Compare it with `standard_user`, which signs in near-instantly.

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

**Actual:** `200 OK` with body `{"reason": "Bad credentials"}`.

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

**Actual:** `201 Created`.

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

**Actual:** `201 Created`.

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

**Actual:** `405 Method Not Allowed`. That code claims DELETE is not supported on the resource, which is false.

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

**Actual:** `500 Internal Server Error`.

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

**Actual:** `200 OK`, and the impossible booking is stored.

**Impact:** Invalid reservations corrupt availability, invoicing (negative nights) and reporting.

---

## Observations not filed as defects

| Observation | Why it is not a defect report |
|---|---|
| `PUT`, `PATCH` and `DELETE` without a token, or with an invalid token, answer `403 Forbidden` | Strictly, a missing or invalid credential is `401 Unauthorized` and `403` means "authenticated but not allowed". Many APIs use `403` here, so the regression suite asserts the current `403` and verifies the booking is unchanged. This would be raised as a discussion point, not a bug. |
| After **Reset App State**, catalogue buttons may still read **Remove** until the page reloads | The cart itself is emptied correctly (asserted in `session.feature`). It is a UI refresh inconsistency worth a low-priority ticket after confirmation. |
