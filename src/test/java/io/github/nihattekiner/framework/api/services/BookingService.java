package io.github.nihattekiner.framework.api.services;

import static io.restassured.RestAssured.given;

import java.util.Map;

import io.github.nihattekiner.framework.api.client.AuthMode;
import io.github.nihattekiner.framework.api.client.SpecFactory;
import io.github.nihattekiner.framework.api.client.TokenManager;
import io.github.nihattekiner.framework.api.models.Booking;
import io.github.nihattekiner.framework.api.models.CreatedBooking;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Client for the {@code /booking} resource.
 *
 * <p>Methods return the raw {@link Response} so step definitions decide what to assert, including
 * the API's non-standard status codes. {@link #createValid(Booking)} is the exception: it is used for
 * test data setup and validates the response itself.
 */
public class BookingService {

    private static final String BOOKINGS = "/booking";
    private static final String BOOKING_BY_ID = "/booking/{id}";
    private static final String INVALID_TOKEN = "invalid-token-0000";

    /** Accepts any body so negative tests can send incomplete payloads (e.g. a {@code Map}). */
    public Response create(Object body) {
        return given().spec(SpecFactory.request()).body(body).post(BOOKINGS);
    }

    public CreatedBooking createValid(Booking booking) {
        return create(booking)
                .then()
                .spec(SpecFactory.okJson())
                .extract()
                .as(CreatedBooking.class);
    }

    public Response get(int bookingId) {
        return given().spec(SpecFactory.request()).pathParam("id", bookingId).get(BOOKING_BY_ID);
    }

    public Response getIds(Map<String, ?> filters) {
        return given().spec(SpecFactory.request()).queryParams(filters).get(BOOKINGS);
    }

    public Response update(int bookingId, Booking booking, AuthMode auth) {
        return authenticated(auth).pathParam("id", bookingId).body(booking).put(BOOKING_BY_ID);
    }

    public Response partialUpdate(int bookingId, Map<String, ?> fields, AuthMode auth) {
        return authenticated(auth).pathParam("id", bookingId).body(fields).patch(BOOKING_BY_ID);
    }

    public Response delete(int bookingId, AuthMode auth) {
        return authenticated(auth).pathParam("id", bookingId).delete(BOOKING_BY_ID);
    }

    private RequestSpecification authenticated(AuthMode auth) {
        RequestSpecification spec = given().spec(SpecFactory.request());
        return switch (auth) {
            case VALID -> spec.cookie("token", TokenManager.token());
            case INVALID -> spec.cookie("token", INVALID_TOKEN);
            case NONE -> spec;
        };
    }
}
