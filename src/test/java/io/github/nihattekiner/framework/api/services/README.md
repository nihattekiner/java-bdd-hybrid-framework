# `api/services` — one method per HTTP call

Every method returns RestAssured's `Response` (status, headers, body) **without judging it**, so tests can also check the API's wrong answers. The only exceptions (`createValid`, `fetchToken`) are used for test preparation and fail immediately if the API misbehaves.

## `HealthService.java`

| Method | HTTP call | What it does |
|---|---|---|
| `ping()` | `GET /ping` | Asks whether the API is alive. |

## `AuthService.java`

| Method | HTTP call | What it does |
|---|---|---|
| `createToken(username, password)` | `POST /auth` | Sends credentials and returns the raw response. |
| `createTokenWithBody(body)` | `POST /auth` | Sends any body (e.g. `{}`) for negative tests. |
| `fetchToken()` | `POST /auth` | Logs in with the configured credentials and returns only the token; fails if no token comes back. Used by `TokenManager`. |

## `BookingService.java`

| Method | HTTP call | What it does |
|---|---|---|
| `create(body)` | `POST /booking` | Creates a booking. Accepts any object so negative tests can send broken bodies. |
| `createValid(booking)` | `POST /booking` | Creates a booking for test preparation and returns it as a `CreatedBooking`; fails unless status is 200 with JSON. |
| `get(id)` | `GET /booking/{id}` | Reads one booking as JSON. |
| `getByRawId(text)` | `GET /booking/{text}` | Same with any text as id, e.g. `abc` (negative test). |
| `getAsXml(id)` | `GET /booking/{id}` | Reads one booking asking for XML (`Accept: application/xml`). |
| `getIds(filters)` | `GET /booking?…` | Returns booking ids matching filters (`firstname`, `lastname`, `checkin`, `checkout`); an empty map lists all ids. |
| `update(id, booking, auth)` | `PUT /booking/{id}` | Replaces all fields. Needs credentials. |
| `partialUpdate(id, fields, auth)` | `PATCH /booking/{id}` | Changes only the given fields. Needs credentials. |
| `delete(id, auth)` | `DELETE /booking/{id}` | Deletes the booking. Needs credentials. |
| `authenticated(auth)` *(private)* | — | Adds the token cookie, Basic header, a fake token, or nothing, depending on `AuthMode`. |
| `basicAuthHeader()` *(private)* | — | Builds `Basic ` + base64(`username:password`). |
