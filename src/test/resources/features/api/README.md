# API test cases: restful-booker (https://restful-booker.herokuapp.com)

**31 scenarios, 54 executions** (Scenario Outline rows counted). The default run excludes the 9 `@known-bug` scenarios, leaving **45 executions**. For Gherkin keywords and tag meanings, see [../README.md](../README.md). API documentation: https://restful-booker.herokuapp.com/apidoc/index.html

## Endpoints covered

| Endpoint | Covered by |
|---|---|
| `GET /ping` | TC-API-001, BUG-API-002 |
| `POST /auth` | TC-API-010 to TC-API-012, BUG-API-001 |
| `POST /booking` | TC-API-020 to TC-API-022, BUG-API-005 to BUG-API-009 |
| `GET /booking/{id}` | TC-API-023, TC-API-024, TC-API-041, TC-API-042 |
| `GET /booking` (+ filters) | TC-API-025 to TC-API-027 |
| `PUT /booking/{id}` | TC-API-028, TC-API-029, TC-API-040 |
| `PATCH /booking/{id}` | TC-API-030 to TC-API-032, TC-API-040 |
| `DELETE /booking/{id}` | TC-API-033, TC-API-040, TC-API-043, BUG-API-003, BUG-API-004 |

## Files

| File | What it covers |
|---|---|
| `health.feature` | Service availability. |
| `auth.feature` | Token issued for valid credentials + JSON schema; no token for wrong, empty, uppercase, one-character or SQL-injection credentials, or an empty body; status code for bad credentials (known defect). |
| `booking.feature` | Create (full, without optional field, Turkish characters, zero and large prices, 100-character names, apostrophes), read as JSON and XML, list and filter by every supported parameter, empty search result, PUT with a token and with Basic auth, PATCH (several fields, single fields, empty body), delete. |
| `booking_negative.feature` | PUT/PATCH/DELETE without a token or with a fake token are refused and change nothing; unknown and non-numeric ids; deleting twice. |
| `known_bugs_api.feature` | Status-code and input-validation defects documented in `docs/BUG_REPORTS.md`. |

## Catalog

| ID | File | Scenario | Executions | Type | Tags |
|---|---|---|---:|---|---|
| `TC-API-001` | `health.feature` | Health check reports the service is up | 1 | Positive | @regression @smoke |
| `TC-API-010` | `auth.feature` | Valid credentials return an access token | 1 | Positive + contract | @regression @smoke |
| `TC-API-011` | `auth.feature` | No token is issued for <case> | 8 | Negative / edge | @regression |
| `TC-API-012` | `auth.feature` | No token is issued for an empty request body | 1 | Negative | @regression |
| `TC-API-020` | `booking.feature` | Create a booking | 1 | Positive + contract | @regression @smoke |
| `TC-API-021` | `booking.feature` | Create a booking without the optional additional needs | 1 | Optional field | @regression |
| `TC-API-022` | `booking.feature` | Create a booking with <case> | 5 | Edge (input) | @regression |
| `TC-API-023` | `booking.feature` | Retrieve a booking by id | 1 | Positive + contract | @regression |
| `TC-API-024` | `booking.feature` | Retrieve a booking as XML | 1 | Content negotiation | @regression |
| `TC-API-025` | `booking.feature` | List all booking ids | 1 | Positive + contract | @regression |
| `TC-API-026` | `booking.feature` | Find a booking by <filter> | 6 | Positive (filters) | @regression |
| `TC-API-027` | `booking.feature` | Searching for a guest who has no booking returns an empty list | 1 | Boundary (empty result) | @regression |
| `TC-API-028` | `booking.feature` | Replace a booking with PUT | 1 | Positive + contract | @regression |
| `TC-API-029` | `booking.feature` | Replace a booking with PUT using Basic authentication instead of a token | 1 | Alternative auth | @regression |
| `TC-API-030` | `booking.feature` | Partially update a booking with PATCH | 1 | Positive | @regression |
| `TC-API-031` | `booking.feature` | Partially update only the <field> | 3 | Positive (single field) | @regression |
| `TC-API-032` | `booking.feature` | A PATCH with an empty body changes nothing | 1 | Edge (empty body) | @regression |
| `TC-API-033` | `booking.feature` | Cancel a booking | 1 | Positive | @regression |
| `TC-API-040` | `booking_negative.feature` | A <operation> request with <credentials> is refused | 6 | Security / negative | @regression |
| `TC-API-041` | `booking_negative.feature` | Requesting a booking that does not exist returns 404 | 1 | Negative | @regression |
| `TC-API-042` | `booking_negative.feature` | Requesting a booking with a non-numeric id returns 404 | 1 | Negative (invalid id) | @regression |
| `TC-API-043` | `booking_negative.feature` | Deleting the same booking twice does not succeed the second time | 1 | Idempotency | @regression |
| `BUG-API-001` | `auth.feature` | Invalid credentials are rejected with 401 Unauthorized | 1 | Known defect | @known-bug |
| `BUG-API-002` | `known_bugs_api.feature` | Health check answers 200 OK | 1 | Known defect | @known-bug |
| `BUG-API-003` | `known_bugs_api.feature` | Deleting a booking answers 200 OK or 204 No Content | 1 | Known defect | @known-bug |
| `BUG-API-004` | `known_bugs_api.feature` | Deleting a booking that does not exist answers 404 Not Found | 1 | Known defect | @known-bug |
| `BUG-API-005` | `known_bugs_api.feature` | Creating a booking without a first name answers 400 Bad Request | 1 | Known defect | @known-bug |
| `BUG-API-006` | `known_bugs_api.feature` | A booking with check-out before check-in is rejected | 1 | Known defect | @known-bug |
| `BUG-API-007` | `known_bugs_api.feature` | A booking with a negative total price is rejected | 1 | Known defect | @known-bug |
| `BUG-API-008` | `known_bugs_api.feature` | A booking with an impossible calendar date is rejected | 1 | Known defect | @known-bug |
| `BUG-API-009` | `known_bugs_api.feature` | A booking with text as the total price is rejected | 1 | Known defect | @known-bug |

**Type legend:** *Positive*: normal use. *+ contract*: the JSON body is also validated against a JSON Schema in `src/test/resources/schemas`. *Negative*: invalid request that must be refused. *Edge*: unusual but valid values. *Idempotency*: repeating the same request. *Known defect*: asserts correct REST behaviour that the API currently breaks.

## Expected-behaviour notes

- Each scenario creates the booking it needs: the public API is shared and reset periodically.
- Date filters: `checkin` returns bookings that check in on or after the date, `checkout` those that check out on or before it. Tests search one day outside the booking's own dates so the result does not depend on exact boundary handling.
- Write requests without valid credentials return `403 Forbidden`; strictly `401` would be more accurate, which is noted as an observation in `docs/BUG_REPORTS.md`.
