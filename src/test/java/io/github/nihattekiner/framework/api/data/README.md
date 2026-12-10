# `api/data` — test data

## `BookingDataFactory.java`

| Method | What it does |
|---|---|
| `randomBooking()` | Returns a new `Booking` with a random first and last name, a price between 50 and 2000, a random deposit flag, a check-in 30–180 days from today and a check-out 1–14 days later, and one of four "additional needs". |

**Why random data?** restful-booker is a public API shared by everyone and wiped regularly. If a test relied on booking #1, someone else could change or delete it. Each test therefore creates its own booking, and random values keep parallel tests apart.

**Why `ThreadLocal<Faker>`?** DataFaker's `Faker` is not guaranteed to be safe when several threads use one instance at the same time, so each thread gets its own.
