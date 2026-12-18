# `ui/components` — parts shared by many pages

A **component** is like a page object, but for a part of the screen that appears on several pages. It extends `BasePage` only to reuse the waiting helpers.

## `HeaderComponent.java` — top bar after sign-in

| Method | What it does |
|---|---|
| `cartBadgeCount()` | The red number on the cart icon; `0` when no number is shown. |
| `isCartBadgeVisible()` | `true` if the red number is shown (it disappears when the cart is empty). |
| `openCart()` | Clicks the cart icon. |
| `logout()` | Opens the burger menu (☰) and clicks **Logout**. |
| `resetAppState()` | Opens the menu, clicks **Reset App State** (empties the cart) and closes the menu. |
| `openAllItems()` | Opens the menu and clicks **All Items** (back to the catalogue). |
| `openMenu()` (private) | Clicks the burger button until the side menu is really open, at most three times. Used by every menu action, because a click right after page load can be ignored. |
| `aboutLinkTarget()` | Opens the menu and returns the address the **About** link points to, without leaving the site. |
