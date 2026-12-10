# `api/steps` — Java behind the API sentences

Annotations work exactly as in UI steps (see `ui/steps/README.md`): `@Given/@When/@Then("sentence")` links a Gherkin sentence to a method, `{string}` captures quoted text, `{int}` a number.

## `CommonApiSteps.java` — checks shared by all API features

| Sentence | What happens |
|---|---|
| `the response status is <code>` | Asserts the exact status code; the failure message includes the start of the response body. |
| `the response status is <a> or <b>` | Asserts the status is one of two codes. |
| `the response status is not a success` | Asserts the status is not 2xx. |
| `the response matches the "<file>" schema` | Validates the JSON body against `src/test/resources/schemas/<file>`. |

## `HealthSteps.java`

| Sentence | What happens |
|---|---|
| `the client checks the service health` | Calls `GET /ping`. |
| `the service reports it is up` | Asserts any 2xx status. |

## `AuthSteps.java`

| Sentence | What happens |
|---|---|
| `the client requests a token with valid credentials` | `POST /auth` with `admin` / `password123`. |
| `the client requests a token with username "<u>" and password "<p>"` | `POST /auth` with any values. |
| `the client requests a token with an empty body` | `POST /auth` with `{}`. |
| `an access token is returned` | Asserts the body contains a non-empty token. |
| `no access token is returned` | Asserts there is no token (a non-JSON body also counts as "no token"). |

## `BookingSteps.java`

| Sentence | What happens |
|---|---|
| `the client is authenticated` | Makes sure a token is available (logs in once). |
| `a booking exists` | Creates a random booking and remembers its id and content. |
| `the client creates a booking with:` (+ field/value table) | Creates a booking from the table. |
| `the client creates a booking without additional needs` | Creates a booking with that optional field left out. |
| `the client creates a booking with first name "..", last name ".." and total price <n>` | Creates a booking with those values (placeholders expanded). |
| `the created booking contains the submitted details` | Asserts a positive id and that the returned booking equals what was sent. |
| `the client retrieves the booking` | `GET /booking/{id}`. |
| `the client retrieves the booking as XML` | Same, asking for XML. |
| `the response is XML containing the booking's first name` | Asserts the body is XML with `<firstname>…</firstname>`. |
| `the retrieved booking matches the created booking` | Field-by-field comparison. |
| `the client lists all booking ids` | `GET /booking` without filters. |
| `the client searches booking ids by "<filter>"` | `GET /booking?…` with: `name`, `first name`, `last name`, `check-in date`, `check-out date`, `check-in and check-out dates`. Dates are chosen one day outside the booking's own dates. |
| `the client searches booking ids for a guest who does not exist` | Filters by a random, unused first name. |
| `the results include the created booking` / `the results are empty` | Asserts the returned id list. |
| `the client replaces the booking with new details` | `PUT` with a token. |
| `the client replaces the booking with new details using Basic authentication` | `PUT` with the Basic header. |
| `the client updates the booking with:` (+ field/value table) | `PATCH` with those fields (numbers and true/false converted to JSON types). |
| `the client sends an empty partial update` | `PATCH` with `{}`. |
| `the booking reflects the new details` | Asserts the response **and** a fresh `GET` equal the expected booking. |
| `the client deletes the booking` | `DELETE` with a token. |
| `the deletion is acknowledged` | Asserts a 2xx status. |
| `the booking can no longer be retrieved` | Asserts a following `GET` returns 404. |

## `BookingNegativeSteps.java`

| Sentence | What happens |
|---|---|
| `the client sends a "<PUT/PATCH/DELETE>" request for the booking with "<no token / an invalid token>"` | Sends a write request with missing or fake credentials. |
| `the booking is unchanged` | Reads the booking again and asserts it still equals the original. |
| `the client retrieves booking <n>` / `the client retrieves booking "<text>"` | `GET` with a number or any text as id. |
| `the client deletes booking <n>` | `DELETE` of a given id. |
| `the client creates a booking without the "<field>" field` | Sends a booking with one required field removed. |
| `the client creates a booking with the text "<text>" as total price` | Sends a text where a number is expected. |
| `the client creates a booking with check-in "<date>" and check-out "<date>"` | Sends specific (possibly invalid) dates. |
