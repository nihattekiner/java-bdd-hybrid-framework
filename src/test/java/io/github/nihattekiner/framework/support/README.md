# `support` — small shared helpers

## `Money.java`

| Method | What it does | Example |
|---|---|---|
| `parse(label)` | Finds the amount inside a price label and returns it as an exact number (`BigDecimal`, never `double`, so cents are never rounded wrongly). | `Money.parse("Item total: $39.98")` → `39.98` |

## `TestText.java`

Gherkin removes spaces at the start and end of every table cell, and long values make tables unreadable. Feature files therefore use placeholders, and `TestText` turns them into real text.

| Method | What it does | Example |
|---|---|---|
| `expand(raw)` | Replaces `[space]` with a space and `[cxN]` with the character `c` repeated `N` times. `null` becomes an empty string. | `expand("[space]standard_user")` → `" standard_user"`<br>`expand("[ax3]")` → `"aaa"` |
