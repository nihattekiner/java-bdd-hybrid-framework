# `api` — REST API tests for restful-booker

This folder groups everything that tests **https://restful-booker.herokuapp.com** ([API docs](https://restful-booker.herokuapp.com/apidoc/index.html)) with RestAssured.

| Sub-folder | Role | Read |
|---|---|---|
| `client/` | Shared request settings, authentication, failure-only logging | [client/README.md](client/README.md) |
| `services/` | One class per API resource, one method per HTTP call | [services/README.md](services/README.md) |
| `models/` | Java classes that mirror the JSON bodies | [models/README.md](models/README.md) |
| `data/` | Realistic random test data | [data/README.md](data/README.md) |
| `steps/` | Java code behind the Gherkin sentences in `features/api` | [steps/README.md](steps/README.md) |

**How an API test flows:** feature file sentence → step method (`steps/`) → service method (`services/`) builds the request from `SpecFactory` (`client/`) with a POJO body (`models/`) → HTTP call → response stored in `ApiContext` → assertions.

## REST basics used here

| Term | Meaning |
|---|---|
| Endpoint | An address of the API, e.g. `/booking/5`. |
| `GET` / `POST` / `PUT` / `PATCH` / `DELETE` | Read / create / replace / partly change / delete. |
| Status code | Number in the response: `200` OK, `201` Created, `400` bad input, `401` not logged in, `403` forbidden, `404` not found, `405` method not allowed, `418` "I'm a teapot", `500` server error. |
| Header | Extra information sent with a request, e.g. `Content-Type: application/json`. |
| Body | The data (JSON here) sent or received. |
| Token | A temporary password returned by `POST /auth`, sent back as the cookie `token=...` to change data. |
| JSON Schema | A description of the expected JSON shape (required fields, types); responses are checked against it. |
