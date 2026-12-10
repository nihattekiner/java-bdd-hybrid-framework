package io.github.nihattekiner.framework.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.api.client.AuthMode;
import io.github.nihattekiner.framework.api.data.BookingDataFactory;
import io.github.nihattekiner.framework.api.models.Booking;
import io.github.nihattekiner.framework.api.models.BookingDates;
import io.github.nihattekiner.framework.api.services.BookingService;
import io.github.nihattekiner.framework.context.ApiContext;
import io.restassured.response.Response;

/** Access control, error handling and input validation steps. */
public class BookingNegativeSteps {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ApiContext api;
    private final BookingService bookingService;

    public BookingNegativeSteps(ApiContext api, BookingService bookingService) {
        this.api = api;
        this.bookingService = bookingService;
    }

    @When("the client sends a {string} request for the booking with {string}")
    public void theClientSendsAWriteRequest(String operation, String credentials) {
        AuthMode auth = switch (credentials) {
            case "no token" -> AuthMode.NONE;
            case "an invalid token" -> AuthMode.INVALID;
            default -> throw new IllegalArgumentException("Unknown credentials: " + credentials);
        };
        int id = api.requireBookingId();
        Response response = switch (operation) {
            case "PUT" -> bookingService.update(id, BookingDataFactory.randomBooking(), auth);
            case "PATCH" -> bookingService.partialUpdate(id, Map.of("firstname", "Intruder"), auth);
            case "DELETE" -> bookingService.delete(id, auth);
            default -> throw new IllegalArgumentException("Unsupported operation: " + operation);
        };
        api.setLastResponse(response);
    }

    @Then("the booking is unchanged")
    public void theBookingIsUnchanged() {
        Response current = bookingService.get(api.requireBookingId());
        assertThat(current.statusCode()).as("booking still exists").isEqualTo(200);
        assertThat(current.as(Booking.class)).usingRecursiveComparison().isEqualTo(api.getExpectedBooking());
    }

    @When("the client retrieves booking {int}")
    public void theClientRetrievesBooking(int bookingId) {
        api.setLastResponse(bookingService.get(bookingId));
    }

    @When("the client retrieves booking {string}")
    public void theClientRetrievesBookingByRawId(String rawId) {
        api.setLastResponse(bookingService.getByRawId(rawId));
    }

    @When("the client deletes booking {int}")
    public void theClientDeletesBooking(int bookingId) {
        api.setLastResponse(bookingService.delete(bookingId, AuthMode.VALID));
    }

    @When("the client creates a booking without the {string} field")
    public void theClientCreatesABookingWithoutField(String field) {
        Map<String, Object> body = MAPPER.convertValue(BookingDataFactory.randomBooking(), new TypeReference<Map<String, Object>>() {
        });
        assertThat(body.remove(field)).as("field '%s' exists in the payload", field).isNotNull();
        api.setLastResponse(bookingService.create(body));
    }

    @When("the client creates a booking with the text {string} as total price")
    public void theClientCreatesABookingWithTextPrice(String text) {
        Map<String, Object> body = MAPPER.convertValue(BookingDataFactory.randomBooking(), new TypeReference<Map<String, Object>>() {
        });
        body.put("totalprice", text);
        api.setLastResponse(bookingService.create(body));
    }

    @When("the client creates a booking with check-in {string} and check-out {string}")
    public void theClientCreatesABookingWithDates(String checkin, String checkout) {
        Booking booking = BookingDataFactory.randomBooking().toBuilder()
                .bookingdates(new BookingDates(checkin, checkout))
                .build();
        api.setLastResponse(bookingService.create(booking));
    }
}
