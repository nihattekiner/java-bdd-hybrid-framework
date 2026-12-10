# `api/models` — JSON as Java objects (POJOs)

A **POJO** ("plain old Java object") is a class with fields only. **Jackson** turns a POJO into JSON when sending and JSON into a POJO when receiving. **Lombok** writes the boring code (getters, setters, constructors, builders) at compile time.

| Lombok / Jackson annotation | Meaning |
|---|---|
| `@Data` | Generates getters, setters, `equals`, `hashCode` and `toString`. |
| `@Getter` / `@Setter` | Generates only getters / setters. |
| `@Builder` | Lets you write `Booking.builder().firstname("Jane").totalprice(150).build()`. `toBuilder = true` adds `booking.toBuilder()` to copy and change one field. |
| `@NoArgsConstructor` / `@AllArgsConstructor` | Empty constructor (needed by Jackson) / constructor with every field. |
| `@JsonInclude(NON_NULL)` | Fields that are `null` are left out of the JSON (used to send incomplete bookings). |
| `@JsonIgnoreProperties(ignoreUnknown = true)` | If the API adds new fields, reading the response does not fail. |

| Class | JSON it represents |
|---|---|
| `Booking` | `{"firstname","lastname","totalprice","depositpaid","bookingdates","additionalneeds"}`: body of POST/PUT and response of GET `/booking/{id}`. |
| `BookingDates` | `{"checkin":"2027-06-01","checkout":"2027-06-05"}`, dates as `yyyy-MM-dd` text. |
| `CreatedBooking` | Response of `POST /booking`: `{"bookingid": 5, "booking": {...}}`. |
| `BookingId` | One element of the `GET /booking` list: `{"bookingid": 5}`. |
| `AuthRequest` | Body of `POST /auth`: `{"username","password"}`. |
| `AuthResponse` | Response of `POST /auth`: `{"token": "..."}` on success or `{"reason": "Bad credentials"}` on failure. |
