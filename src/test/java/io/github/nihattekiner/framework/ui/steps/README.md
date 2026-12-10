# `ui/steps` — Java behind the UI sentences

## How a sentence finds its Java method

```gherkin
When the customer signs in as "standard_user"            # in login.feature
```

```java
@When("the customer signs in as {string}")              // in LoginSteps.java
public void theCustomerSignsInAs(String username) { ... }
```

Cucumber reads the sentence, finds the annotation with the same text, and calls the method. `{string}` captures the text in quotes and passes it as a parameter.

| Annotation / expression | Meaning |
|---|---|
| `@Given("...")` | A precondition (the state before the action). |
| `@When("...")` | The action the user performs. |
| `@Then("...")` | The expected result; these methods contain assertions. |
| `{string}` | Any text inside double quotes → `String` parameter. |
| `{int}` | A whole number (negative allowed) → `int` parameter. |
| `{word}` | A single word without spaces → `String` parameter. |
| Data table after a sentence ending in `:` | Passed as `List<String>` (one column) or `DataTable` (several columns). |

Cucumber does not care whether a sentence starts with Given, When, Then, And or But: `@Given` / `@When` / `@Then` only document intent. Assertions use **AssertJ** (`assertThat(actual).isEqualTo(expected)`); `SoftAssertions` collect several checks and report all failures at once.

## `LoginSteps.java`

| Sentence | What happens |
|---|---|
| `the customer is on the login page` | Opens the website. |
| `the customer is signed in as "<user>"` | Opens the site, signs in with the demo password, waits for the catalogue. |
| `the customer signs in as "<user>"` | Records the time, then signs in with the demo password. |
| `the customer signs in as "<user>" using the Enter key` | Signs in by pressing Enter. |
| `the customer signs in with username "<u>" and password "<p>"` | Signs in with any values (placeholders such as `[space]` are expanded). |
| `the customer opens "<path>" without signing in` | Opens a protected address directly. |
| `the customer dismisses the login error` | Clicks the X on the error. |
| `the product catalogue is displayed` | Asserts the catalogue appears. |
| `the login error "<text>" is shown` | Asserts the exact error text. |
| `no login error is shown` | Asserts the error banner is gone. |
| `the login page is displayed` | Asserts the login form is visible. |
| `the password field masks the input` | Asserts the field type is `password`. |

## `InventorySteps.java`

| Sentence | What happens |
|---|---|
| `the customer sorts products by "<option>"` | Chooses a sort option. |
| `the products are sorted by <name/price> in <ascending/descending> order` | Reads names or prices and asserts the order. |
| `the selected sort option is "<option>"` | Asserts the dropdown value. |
| `the catalogue shows <n> products` | Asserts how many products are listed. |
| `every product has a name, a price and an image` | Soft-asserts no name is blank, every price is above 0, every image has an address. |
| `the customer adds the following products to the cart:` (+ list) | Clicks **Add to cart** for each product. `the customer has added ...` does the same as a precondition. |
| `the customer adds all products to the cart` | Adds every product on the page. |
| `the customer removes "<product>" from the catalogue` | Clicks **Remove** on the catalogue. |
| `the button of "<product>" reads "<text>"` | Asserts the button label. |
| `the customer opens the product "<product>"` | Opens the details page. |
| `the product details show "<name>" priced at "<price>"` | Asserts name and price on the details page. |
| `the customer adds the product to the cart from its details page` | Clicks **Add to cart** on the details page. |
| `the customer goes back to the products` | Clicks **Back to products**. |
| `the customer refreshes the page` | Reloads and waits for the catalogue. |
| `the customer opens the product catalogue directly` | Opens `/inventory.html` by address. |
| `the cart badge shows <n>` | Asserts the red number on the cart icon. |

## `CartCheckoutSteps.java`

| Sentence | What happens |
|---|---|
| `the customer opens the cart` | Clicks the cart icon and waits for the cart. |
| `the cart contains:` (+ product/price table) | Asserts the exact rows of the cart, in order. |
| `every product in the cart has quantity 1` | Asserts every quantity is 1. |
| `the cart has no products` | Asserts the cart list is empty. |
| `the customer removes "<product>" from the cart` | Clicks **Remove** on the cart page. |
| `the customer continues shopping` | Clicks **Continue Shopping**. |
| `the customer clicks Checkout` | Clicks **Checkout** without waiting for the next page (used to prove an empty cart should be blocked). |
| `the customer is on the cart page` | Asserts the address is `/cart.html`. |
| `the cart is empty` | Asserts the cart badge is not shown. |
| `the customer proceeds to checkout` | Opens the cart, clicks **Checkout**, waits for the information form. |
| `the customer submits the checkout form with first name "..", last name ".." and postal code ".."` | Fills the form (placeholders expanded) and clicks **Continue**. |
| `the customer submits valid checkout information` | Fills the form with random realistic data (DataFaker) and waits for the overview. |
| `the customer cancels the checkout information step` | Clicks **Cancel** on step one. |
| `the customer dismisses the checkout error` / `no checkout error is shown` | Closes the error / asserts it is gone. |
| `the checkout error "<text>" is shown` | Asserts the validation text. |
| `the checkout overview is displayed` | Asserts step two (overview) is shown. |
| `the overview lists the products:` (+ list) | Asserts the products in the summary. |
| `the item total is "<$>"` / `the order total is "<$>"` | Asserts an exact amount. |
| `the tax is <n>% of the item total` | Calculates `item total × n / 100`, rounded to cents, and compares it with the tax shown. |
| `the order total equals the item total plus tax` | Asserts total = item total + tax. |
| `the customer cancels the checkout overview` | Clicks **Cancel** on step two. |
| `the customer finishes the order` | Clicks **Finish**. |
| `the order confirmation "<text>" is shown` | Asserts the confirmation title. |
| `the customer goes back home` | Clicks **Back Home**. |

## `SessionSteps.java`

| Sentence | What happens |
|---|---|
| `the customer signs out` | Menu → **Logout**. |
| `the customer resets the app state` | Menu → **Reset App State**. |
| `the customer goes back in the browser` | Browser Back button. |
| `the customer opens All Items from the menu` | Menu → **All Items**. |
| `the About link points to "<host>"` | Asserts the About link address contains the host. |

## `KnownDefectSteps.java` (used only by `@known-bug` scenarios)

| Sentence | What happens |
|---|---|
| `every product shows a distinct image` | Asserts no two products share an image. |
| `the customer enters first name "..", last name ".." and postal code ".."` | Types the form **without** submitting. |
| `the checkout form shows first name "..", last name ".." and postal code ".."` | Asserts what is actually inside each field. |
| `the catalogue shows the following prices:` (+ table) | Compares every product's price with the published list. |
| `the product catalogue is displayed within the acceptable sign-in time` | Measures sign-in time against `ui.login.max.duration.ms`. |
