package io.github.nihattekiner.framework.api.services;

import static io.restassured.RestAssured.given;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import io.github.nihattekiner.framework.api.client.AuthMode;
import io.github.nihattekiner.framework.api.client.SpecFactory;
import io.github.nihattekiner.framework.api.client.TokenManager;
import io.github.nihattekiner.framework.api.models.Booking;
import io.github.nihattekiner.framework.api.models.CreatedBooking;
import io.github.nihattekiner.framework.config.ConfigManager;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Talks to the {@code /booking} endpoints of restful-booker: create, read, search, update, delete.
 *
 * <p>Methods return the raw {@link Response} so step definitions decide what to assert, including
 * the API's non-standard status codes. {@link #createValid(Booking)} is the exception: it is used for
 * test data setup and validates the response itself.
 */
public class BookingService {

    private static final String BOOKINGS = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";
    private static final String INVALID_TOKEN = "invalid-token-0000";

    /** {@code POST /booking}. Accepts any body so negative tests can send incomplete payloads (e.g. a {@code Map}). */
    public Response create(Object body) {
        return given().spec(SpecFactory.request()).body(body).post(BOOKINGS);
    }

    /** {@code POST /booking} for test-data setup: fails immediately unless the API answers 200 with JSON. */
    public CreatedBooking createValid(Booking booking) {
        return create(booking)
                .then()
                .spec(SpecFactory.okJson())
                .extract()
                .as(CreatedBooking.class);
    }

    /** {@code GET /booking/{id}} as JSON. */
    public Response get(int bookingId) {
        return given().spec(SpecFactory.request()).pathParam("id", bookingId).get(BOOKING_BY_ID);
    }

    /** {@code GET /booking/{id}} with any text as the id, e.g. "abc", for negative tests. */
    public Response getByRawId(String rawId) {
        return given().spec(SpecFactory.request()).pathParam("id", rawId).get(BOOKING_BY_ID);
    }

    /** {@code GET /booking/{id}} asking for XML instead of JSON ({@code Accept: application/xml}). */
    public Response getAsXml(int bookingId) {
        return given().spec(SpecFactory.request()).accept("application/xml").pathParam("id", bookingId).get(BOOKING_BY_ID);
    }

    /** {@code GET /booking?...}: ids of the bookings matching the filters (an empty map lists all). */
    public Response getIds(Map<String, ?> filters) {
        return given().spec(SpecFactory.request()).queryParams(filters).get(BOOKINGS);
    }

    /** {@code PUT /booking/{id}}: replaces every field of the booking. */
    public Response update(int bookingId, Booking booking, AuthMode auth) {
        return authenticated(auth).pathParam("id", bookingId).body(booking).put(BOOKING_BY_ID);
    }

    /** {@code PATCH /booking/{id}}: changes only the fields present in the body. */
    public Response partialUpdate(int bookingId, Map<String, ?> fields, AuthMode auth) {
        return authenticated(auth).pathParam("id", bookingId).body(fields).patch(BOOKING_BY_ID);
    }

    /** {@code DELETE /booking/{id}}. */
    public Response delete(int bookingId, AuthMode auth) {
        return authenticated(auth).pathParam("id", bookingId).delete(BOOKING_BY_ID);
    }

    /** Starts a request carrying the credentials described by {@code auth}. */
    private RequestSpecification authenticated(AuthMode auth) {
        RequestSpecification spec = given().spec(SpecFactory.request());
        return switch (auth) {
            case VALID -> spec.cookie("token", TokenManager.token());
            case BASIC -> spec.header("Authorization", basicAuthHeader());
            case INVALID -> spec.cookie("token", INVALID_TOKEN);
            case NONE -> spec;
        };
    }

    private static String basicAuthHeader() {
        String credentials = ConfigManager.get("api.username") + ":" + ConfigManager.get("api.password");
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
