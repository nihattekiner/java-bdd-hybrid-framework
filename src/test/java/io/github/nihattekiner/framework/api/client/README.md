# `api/client` — shared request settings

## `SpecFactory.java`

RestAssured lets you prepare reusable "specifications" (templates) for requests and responses.

| Method | What it does |
|---|---|
| `request()` | Returns a request template with: base address from the config, `Content-Type: application/json`, `Accept: application/json` (restful-booker answers `418` to anything else when creating a booking), connection and read timeouts, and the recording filter. Every service starts its requests from it. |
| `okJson()` | Returns a response template that expects status `200`, a JSON body and a response faster than `api.max.response.time.ms`. Used when a call is only a preparation step (e.g. creating test data), so a broken preparation fails immediately with a clear message. |

## `TokenManager.java`

| Method | What it does |
|---|---|
| `token()` | Returns a valid auth token. The first call logs in via `POST /auth`; later calls reuse the same token until `api.token.ttl.minutes` passes. `synchronized` = only one thread at a time can refresh it. |
| `invalidate()` | Forgets the token so the next call logs in again. |

## `AuthMode.java`

| Value | Meaning |
|---|---|
| `VALID` | Send a real token as the cookie `token=...`. |
| `BASIC` | Send `Authorization: Basic <base64 of admin:password123>` instead (restful-booker supports both). |
| `INVALID` | Send a made-up token (negative tests). |
| `NONE` | Send no credentials (negative tests). |

## `ExchangeRecorderFilter.java`

A RestAssured **filter** sees every request and response passing through.

| Method | What it does |
|---|---|
| `filter(request, responseSpec, context)` | Lets the request go (`context.next(...)`), then saves a readable text copy of the request and response. |
| `describe(...)` *(private)* | Builds that text: method, address, headers, cookies (values hidden), bodies. |
| `mask(...)` *(private)* | Replaces the values of `"token"` and `"password"` with `***`. |

## `ApiExchangeRecorder.java`

| Method | What it does |
|---|---|
| `record(text)` | Adds one request/response text to the current thread's list. |
| `exchanges()` | Returns a copy of the list. |
| `clear()` | Empties the list. `ApiHooks` prints the list only when a scenario fails. |
