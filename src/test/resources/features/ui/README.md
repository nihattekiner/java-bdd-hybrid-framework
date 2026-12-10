# UI test cases: Swag Labs (https://www.saucedemo.com)

**48 scenarios, 84 executions** (Scenario Outline rows counted). The default run excludes the 10 `@known-bug` scenarios (11 executions), leaving **73 executions**. For Gherkin keywords and tag meanings, see [../README.md](../README.md).

## Test accounts used

All accounts use the password `secret_sauce`, published on the login page of the site.

| Account | Purpose on the demo site |
|---|---|
| `standard_user` | Normal customer: everything works. Used by most scenarios. |
| `locked_out_user` | Blocked account: sign-in must be refused. |
| `problem_user` | Account with deliberate defects (images, sorting, form). |
| `performance_glitch_user` | Account with a deliberate delay at sign-in. |
| `error_user` | Account with deliberate errors (sorting, cart, checkout). |
| `visual_user` | Account with deliberate visual defects (prices, layout). |

## Files

| File | Area | What it covers |
|---|---|---|
| `login.feature` | Sign-in | Every account type, missing input, wrong credentials, case and whitespace handling, hostile input (SQL injection, script tag, 300 characters, non-ASCII), dismissing the error, password masking, the Enter key, protected pages without sign-in. |
| `inventory.feature` | Product catalogue | Product count and data, default and chosen sort orders, cart badge (0, 1, 3, 6 items), button label changes, product details page, page refresh. |
| `cart.feature` | Shopping cart | Cart content and prices, quantity, removing items (down to zero), Continue Shopping, empty cart. |
| `checkout.feature` | Checkout | Required-field validation, dismissing errors, unusual but valid input (Turkish characters, apostrophes, letters in postal code, 50-character names), Cancel on both steps, order summary, 8% tax and totals, full purchase, Back Home, buying every product. |
| `session.feature` | Session & navigation | Sign-out protection, Back button after sign-out, Reset App State, All Items and About menu links. |
| `known_bugs_ui.feature` | Known defects | 10 defects documented in `docs/BUG_REPORTS.md`. |

## Catalog

| ID | File | Scenario | Executions | Type | Tags |
|---|---|---|---:|---|---|
| `TC-UI-001` | `login.feature` | Accepted account "<user>" can sign in | 5 | Positive | @regression @smoke |
| `TC-UI-002` | `login.feature` | Locked-out account is denied access with a clear message | 1 | Negative | @regression |
| `TC-UI-003` | `login.feature` | Sign-in is rejected for <case> | 17 | Negative / edge | @regression |
| `TC-UI-004` | `login.feature` | The login error can be dismissed | 1 | Usability | @regression |
| `TC-UI-005` | `login.feature` | The password is masked while typing | 1 | Security | @regression |
| `TC-UI-006` | `login.feature` | The customer can sign in with the Enter key | 1 | Positive (keyboard) | @regression |
| `TC-UI-007` | `login.feature` | Protected page <page> requires sign-in | 6 | Security / negative | @regression |
| `TC-UI-010` | `inventory.feature` | The catalogue lists six products, each with a name, a price and an image | 1 | Positive | @regression |
| `TC-UI-011` | `inventory.feature` | The catalogue is sorted by name from A to Z by default | 1 | Positive (default state) | @regression |
| `TC-UI-012` | `inventory.feature` | Customer sorts the catalogue by <option> | 4 | Positive | @regression |
| `TC-UI-013` | `inventory.feature` | Cart badge reflects the number of added products | 1 | Positive | @regression @smoke |
| `TC-UI-014` | `inventory.feature` | Removing a product from the catalogue updates the cart badge | 1 | Positive | @regression |
| `TC-UI-015` | `inventory.feature` | Adding every product shows six on the cart badge | 1 | Boundary (max) | @regression |
| `TC-UI-016` | `inventory.feature` | Removing the only product hides the cart badge | 1 | Boundary (zero) | @regression |
| `TC-UI-017` | `inventory.feature` | The product button switches between "Add to cart" and "Remove" | 1 | State change | @regression |
| `TC-UI-018` | `inventory.feature` | The product details page shows the same name and price as the catalogue | 1 | Data consistency | @regression |
| `TC-UI-019` | `inventory.feature` | A product can be added to the cart from its details page | 1 | Alternative flow | @regression |
| `TC-UI-020` | `inventory.feature` | The cart survives a page refresh | 1 | Persistence | @regression |
| `TC-UI-030` | `cart.feature` | The cart lists the selected products with their prices | 1 | Positive | @regression |
| `TC-UI-031` | `cart.feature` | Removing a product on the cart page | 1 | Positive | @regression |
| `TC-UI-032` | `cart.feature` | Removing every product leaves an empty cart | 1 | Boundary (zero) | @regression |
| `TC-UI-033` | `cart.feature` | Continue Shopping returns to the catalogue and keeps the cart | 1 | Alternative flow | @regression |
| `TC-UI-034` | `cart.feature` | An empty cart shows no products | 1 | Boundary (empty) | @regression |
| `TC-UI-040` | `checkout.feature` | Checkout is blocked when <missing> | 4 | Negative (validation) | @regression |
| `TC-UI-041` | `checkout.feature` | The checkout error can be dismissed | 1 | Usability | @regression |
| `TC-UI-042` | `checkout.feature` | The checkout form accepts <case> | 5 | Edge (input) | @regression |
| `TC-UI-043` | `checkout.feature` | Cancelling on the information step returns to the cart | 1 | Alternative flow | @regression |
| `TC-UI-044` | `checkout.feature` | The overview lists the products being bought | 1 | Data consistency | @regression |
| `TC-UI-045` | `checkout.feature` | Tax is 8% of the item total | 1 | Calculation | @regression |
| `TC-UI-046` | `checkout.feature` | Cancelling on the overview returns to the catalogue and keeps the cart | 1 | Alternative flow | @regression |
| `TC-UI-047` | `checkout.feature` | Customer completes a purchase | 1 | End-to-end | @regression @smoke |
| `TC-UI-048` | `checkout.feature` | Back Home after an order returns to an empty catalogue | 1 | Alternative flow | @regression |
| `TC-UI-049` | `checkout.feature` | Buying every product gives the correct totals | 1 | Boundary (max) / calculation | @regression |
| `TC-UI-060` | `session.feature` | Signing out ends the session | 1 | Security | @regression |
| `TC-UI-061` | `session.feature` | The browser Back button does not reopen the catalogue after signing out | 1 | Security / navigation | @regression |
| `TC-UI-062` | `session.feature` | Resetting the app state empties the cart | 1 | Positive | @regression |
| `TC-UI-063` | `session.feature` | "All Items" in the menu returns to the catalogue | 1 | Navigation | @regression |
| `TC-UI-064` | `session.feature` | "About" in the menu points to the Sauce Labs website | 1 | Navigation | @regression |
| `BUG-UI-001` | `known_bugs_ui.feature` | Every product shows its own image for problem_user | 1 | Known defect | @known-bug |
| `BUG-UI-002` | `known_bugs_ui.feature` | Sorting by name Z to A works for problem_user | 1 | Known defect | @known-bug |
| `BUG-UI-003` | `known_bugs_ui.feature` | problem_user can enter all checkout information | 1 | Known defect | @known-bug |
| `BUG-UI-004` | `known_bugs_ui.feature` | error_user can complete an order | 1 | Known defect | @known-bug |
| `BUG-UI-005` | `known_bugs_ui.feature` | visual_user sees the published catalogue prices | 1 | Known defect | @known-bug |
| `BUG-UI-006` | `known_bugs_ui.feature` | performance_glitch_user signs in within the acceptable time | 1 | Known defect | @known-bug |
| `BUG-UI-007` | `known_bugs_ui.feature` | Checkout cannot be started with an empty cart | 1 | Known defect | @known-bug |
| `BUG-UI-008` | `known_bugs_ui.feature` | Checkout rejects a first name made only of spaces | 1 | Known defect | @known-bug |
| `BUG-UI-009` | `known_bugs_ui.feature` | Sorting works for error_user | 1 | Known defect | @known-bug |
| `BUG-UI-010` | `known_bugs_ui.feature` | <user> can add every product to the cart | 2 | Known defect | @known-bug |

**Type legend:** *Positive*: the normal, expected use. *Negative*: wrong input or action that must be refused. *Edge / boundary*: unusual but possible values (empty, maximum, special characters). *Alternative flow*: a valid route other than the main one (Cancel, Continue Shopping). *Known defect*: asserts correct behaviour that the application currently breaks.

## Expected-behaviour notes

- Swag Labs has no password-strength rules: only the exact demo credentials are accepted, so every other value (one character, wrong case, extra spaces) must give "Username and password do not match any user in this service".
- When both fields are empty, the username is validated first, so "Username is required" is expected.
- The tax rate on the demo site is 8% of the item total, rounded to cents.
