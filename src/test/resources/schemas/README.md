# `schemas` — the expected shape of API responses

A **JSON Schema** describes what a JSON document must look like: which fields are required, their types (text, number, true/false), and formats such as `yyyy-MM-dd` dates. A test such as `the response matches the "booking-schema.json" schema` checks the real response against it. That is "contract testing": it catches a missing or renamed field even when nobody wrote a specific assertion for it.

The files use JSON Schema draft-04, the version supported by RestAssured's `json-schema-validator` module.

| File | Response it describes | Used in |
|---|---|---|
| `auth-schema.json` | `POST /auth` success: exactly one non-empty `token` text. | TC-API-010 |
| `created-booking-schema.json` | `POST /booking`: positive integer `bookingid` + a full `booking` object. | TC-API-020 |
| `booking-schema.json` | `GET`/`PUT /booking/{id}`: names (text), `totalprice` (integer), `depositpaid` (true/false), `bookingdates` with `yyyy-MM-dd` dates, optional `additionalneeds`. | TC-API-023, TC-API-028 |
| `booking-ids-schema.json` | `GET /booking`: a list of `{"bookingid": <positive integer>}` objects. | TC-API-025 |
