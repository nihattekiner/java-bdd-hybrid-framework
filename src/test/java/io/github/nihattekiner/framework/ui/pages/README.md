# `ui/pages` — one class per web page

**Page Object Model in one sentence:** every web page gets a Java class that knows where its fields and buttons are and offers actions with human names (`signIn`, `addToCart`). Tests talk to these classes, never to raw HTML. When the website changes, only the page class is updated.

**Locators:** each page lists its elements as `private static final By` constants, e.g. `By.id("login-button")`. A `By` is an "address" of an element: by id, by CSS class, by CSS selector or by XPath.

## `BasePage.java` — helpers every page inherits

| Method | What it does |
|---|---|
| `visible(locator)` | Waits until the element is on screen, then returns it. |
| `allVisible(locator)` | Same for a list of elements. |
| `click(locator)` | Waits until the element can be clicked, then clicks; retries if something briefly covers it (e.g. the sliding menu). |
| `type(locator, text)` | Clears the field and types the text (an empty text leaves the field empty). |
| `text(locator)` | Returns the visible text of the element. |
| `textOnceItReads(locator, expected)` | Waits (up to the explicit timeout) for the element to show the expected text, then returns what it shows. For text that changes after a re-render. |
| `texts(locator)` | Returns the texts of all matching elements. |
| `value(locator)` | Returns what is currently written inside an input field. |
| `isPresent(locator)` | `true` if at least one such element exists, visible or not (no waiting). |
| `isVisible(locator)` | `true` if the element exists and is visible right now (no waiting). |
| `waitForUrlContaining(text)` | Waits until the address bar contains the text. |
| `currentUrl()` | Returns the address currently in the browser. |
| `refreshPage()` | Reloads the page (F5). |
| `goBackInBrowser()` | Browser Back button. |

All waiting uses **explicit waits** (`WebDriverWait`): never `Thread.sleep`, never PageFactory. See ADR-004 and ADR-005 in `docs/DECISIONS.md`.

## `LoginPage.java` — https://www.saucedemo.com

| Method | What it does |
|---|---|
| `open()` | Goes to the website and waits for the username field. |
| `openPath(path)` | Opens any address of the site directly, e.g. `/cart.html`, without signing in. |
| `signIn(user, password)` | Types both fields and clicks **Login**. |
| `signInWithEnterKey(user, password)` | Types both fields and presses **Enter** instead of clicking. |
| `errorMessage()` | Returns the red error text, e.g. "Epic sadface: Username is required". |
| `dismissError()` | Clicks the **X** on the error banner. |
| `isErrorGone()` | `true` when the error banner has disappeared. |
| `passwordFieldType()` | Returns the field's HTML type; `"password"` means the characters are hidden as dots. |
| `isDisplayed()` | `true` if the login form appears (waits a little). |

## `InventoryPage.java` — the product catalogue (`/inventory.html`)

| Method | What it does |
|---|---|
| `openDirectly()` | Types `/inventory.html` into the address bar. |
| `waitUntilLoaded()` | Waits until the product list is visible. |
| `isDisplayed()` | `true` if the product list is visible now. |
| `sortBy(option)` | Chooses an option in the sort dropdown, e.g. "Price (low to high)". |
| `selectedSortOption()` | Returns the option currently selected. |
| `productNames()` | All product names, in display order. |
| `productPrices()` | All prices as numbers, in display order. |
| `productImageSources()` | The image address of every product. |
| `priceOf(name)` | Price label of one product, e.g. "$29.99". |
| `buttonTextOf(name)` | Text on the product's button: "Add to cart" or "Remove". |
| `buttonTextOf(name, expected)` | Same, but gives the button time to change to the expected text first (used after going back to the catalogue). |
| `addToCart(name)` / `removeFromCart(name)` | Clicks the product's button. |
| `openProduct(name)` | Clicks the product name to open its details page. |

## `ProductDetailsPage.java` — one product (`/inventory-item.html?id=N`)

| Method | What it does |
|---|---|
| `name()` / `price()` | Name and price shown on the details page. |
| `addToCart()` | Clicks **Add to cart** on the details page. |
| `backToProducts()` | Clicks **Back to products**. |

## `CartPage.java` — the cart (`/cart.html`)

| Method | What it does |
|---|---|
| `waitUntilLoaded()` | Waits until the cart list is visible. |
| `lines()` | Every row as a `CartLine(product, price)`; empty list when the cart is empty. |
| `quantities()` | The quantity of every row, e.g. `["1", "1"]`. |
| `remove(name)` | Clicks **Remove** on that product's row. |
| `continueShopping()` | Clicks **Continue Shopping**. |
| `checkout()` | Clicks **Checkout**. |
| `isCurrentPage()` | `true` if the browser is on `/cart.html`. |
| `CartLine` (record) | A tiny data holder: one product name and its price. |

## `CheckoutInformationPage.java` — "Checkout: Your Information" (`/checkout-step-one.html`)

| Method | What it does |
|---|---|
| `waitUntilLoaded()` | Waits for the first-name field. |
| `enter(first, last, postal)` | Types the three fields. |
| `submit()` | Clicks **Continue**. |
| `cancel()` | Clicks **Cancel** (back to the cart). |
| `errorMessage()` | Validation text, e.g. "Error: Last Name is required". |
| `dismissError()` / `isErrorGone()` | Closes the error banner / checks it is gone. |
| `firstName()`, `lastName()`, `postalCode()` | What is currently written in each field. |

## `CheckoutOverviewPage.java` — "Checkout: Overview" (`/checkout-step-two.html`)

| Method | What it does |
|---|---|
| `waitUntilLoaded()` | Waits for the total line. |
| `productNames()` | Products listed in the summary. |
| `itemTotal()`, `tax()`, `total()` | The three amounts as numbers. |
| `finish()` | Clicks **Finish** to place the order. |
| `cancel()` | Clicks **Cancel** (back to the catalogue). |

## `CheckoutCompletePage.java` — "Checkout: Complete!" (`/checkout-complete.html`)

| Method | What it does |
|---|---|
| `confirmationMessage()` | Returns "Thank you for your order!". |
| `backHome()` | Clicks **Back Home**. |
