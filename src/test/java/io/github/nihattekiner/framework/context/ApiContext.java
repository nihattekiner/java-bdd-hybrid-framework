package io.github.nihattekiner.framework.context;

import io.github.nihattekiner.framework.api.models.Booking;
import io.restassured.response.Response;
import lombok.Getter;
import lombok.Setter;

/**
 * Per-scenario API state, shared between step classes by PicoContainer.
 *
 * <p>{@code expectedBooking} is the state the server should hold for {@code bookingId}; steps that
 * change the booking update it, so later assertions always compare against the latest truth.
 */
@Getter
@Setter
public class ApiContext {

    private Response lastResponse;
    private Integer bookingId;
    private Booking expectedBooking;

    public Response response() {
        if (lastResponse == null) {
            throw new IllegalStateException("No API response recorded yet in this scenario");
        }
        return lastResponse;
    }

    public int requireBookingId() {
        if (bookingId == null) {
            throw new IllegalStateException("No booking was created in this scenario");
        }
        return bookingId;
    }
}
