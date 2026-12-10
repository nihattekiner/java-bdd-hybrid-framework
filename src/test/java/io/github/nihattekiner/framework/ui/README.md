# `ui` — browser tests for Swag Labs

This folder groups everything that tests **https://www.saucedemo.com** through a real browser with Selenium WebDriver.

| Sub-folder | Role | Read |
|---|---|---|
| `driver/` | Starts, shares and closes browsers | [driver/README.md](driver/README.md) |
| `pages/` | One class per web page (Page Object Model) | [pages/README.md](pages/README.md) |
| `components/` | Screen parts shared by several pages (header, menu) | [components/README.md](components/README.md) |
| `steps/` | Java code behind the Gherkin sentences in `features/ui` | [steps/README.md](steps/README.md) |

**How a UI test flows:** feature file sentence → step method (`steps/`) → page object method (`pages/`) → Selenium → browser (started by `driver/`, opened and closed by `hooks/`).
