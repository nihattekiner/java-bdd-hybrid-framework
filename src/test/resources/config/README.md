# `config` — settings files

`ConfigManager` (in `src/test/java/.../config`) reads these files. A value given on the command line (`-Dkey=value`) or as an environment variable (`KEY=value`, dots become underscores) always wins over the files.

| File | When it is used |
|---|---|
| `config.properties` | Always: the base values. |
| `config-local.properties` | Laid on top when `-Denv=local` (the default). Visible browser. |
| `config-ci.properties` | Laid on top when `-Denv=ci` (GitHub Actions). Headless browser, longer waits. |

## Every key

| Key | Default | Meaning |
|---|---|---|
| `browser` | `chrome` | `chrome`, `firefox` or `edge`. |
| `headless` | `false` (local), `true` (ci) | `true` = run the browser without a window. |
| `remote` | `false` | `true` = use the Selenium Grid at `grid.url` instead of a local browser. |
| `grid.url` | `http://localhost:4444` | Selenium Grid address (see `docker-compose.yml`). |
| `window.width` / `window.height` | `1920` / `1080` | Browser window size. |
| `ui.base.url` | `https://www.saucedemo.com` | Website under test. |
| `ui.password` | `secret_sauce` | Shared demo password shown on the site's login page. |
| `ui.explicit.wait.seconds` | `10` (local), `15` (ci) | Longest wait for an element before a step fails. |
| `ui.page.load.timeout.seconds` | `30` | Longest wait for a page to load. |
| `ui.login.max.duration.ms` | `2500` | Sign-in time limit used by BUG-UI-006. |
| `api.base.url` | `https://restful-booker.herokuapp.com` | API under test. |
| `api.username` / `api.password` | `admin` / `password123` | Public demo credentials from the API docs. |
| `api.timeout.ms` | `30000` | Connection and read timeout for HTTP calls. |
| `api.max.response.time.ms` | `20000` | Response-time budget checked for setup calls. Generous because the free Heroku server can take seconds to wake up. |
| `api.token.ttl.minutes` | `5` | How long a fetched token is reused. |

To add a new environment (e.g. staging), create `config-staging.properties` with only the keys that differ and run `mvn test -Denv=staging`. Never put real secrets in these files; use environment variables or CI secrets.
