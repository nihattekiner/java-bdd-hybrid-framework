package io.github.nihattekiner.framework.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.api.client.AuthMode;
import io.github.nihattekiner.framework.api.client.TokenManager;
import io.github.nihattekiner.framework.api.data.BookingDataFactory;
import io.github.nihattekiner.framework.api.models.Booking;
import io.github.nihattekiner.framework.api.models.BookingDates;
import io.github.nihattekiner.framework.api.models.BookingId;
import io.github.nihattekiner.framework.api.models.CreatedBooking;
import io.github.nihattekiner.framework.api.services.BookingService;
import io.github.nihattekiner.framework.context.ApiContext;
import io.github.nihattekiner.framework.support.TestText;
import io.restassured.response.Response;

/**
 * Step definitions for creating, reading, searching, updating and deleting bookings ({@code booking.feature}).
 */
public class BookingSteps {

    private final ApiContext api;
    private final BookingService bookingService;

    public BookingSteps(ApiContext api, BookingService bookingService) {
        this.api = api;
        this.bookingService = bookingService;
    }

    // ------------------------------------------------------------------ setup

    @Given("the client is authenticated")
    public void theClientIsAuthenticated() {
        assertThat(TokenManager.token()).as("auth token").isNotBlank();
    }

    @Given("a booking exists")
    public void aBookingExists() {
        Booking booking = BookingDataFactory.randomBooking();
        CreatedBooking created = bookingService.createValid(booking);
        api.setBookingId(created.getBookingid());
        api.setExpectedBooking(booking);
    }

    // ------------------------------------------------------------------ create / read

    @When("the client creates a booking with:")
    public void theClientCreatesABookingWith(Map<String, String> fields) {
        Booking booking = Booking.builder()
                .firstname(fields.get("firstname"))
                .lastname(fields.get("lastname"))
                .totalprice(Integer.valueOf(fields.get("totalprice")))
                .depositpaid(Boolean.valueOf(fields.get("depositpaid")))
                .bookingdates(new BookingDates(fields.get("checkin"), fields.get("checkout")))
                .additionalneeds(fields.get("additionalneeds"))
                .build();
        api.setExpectedBooking(booking);
        api.setLastResponse(bookingService.create(booking));
    }

    @When("the client creates a booking without additional needs")
    public void theClientCreatesABookingWithoutAdditionalNeeds() {
        Booking booking = BookingDataFactory.randomBooking().toBuilder().additionalneeds(null).build();
        api.setExpectedBooking(booking);
        api.setLastResponse(bookingService.create(booking));
    }

    @When("the client creates a booking with first name {string}, last name {string} and total price {int}")
    public void theClientCreatesABookingWithNamesAndPrice(String firstName, String lastName, int totalPrice) {
        Booking booking = BookingDataFactory.randomBooking().toBuilder()
                .firstname(TestText.expand(firstName))
                .lastname(TestText.expand(lastName))
                .totalprice(totalPrice)
                .build();
        api.setExpectedBooking(booking);
        api.setLastResponse(bookingService.create(booking));
    }

    @Then("the created booking contains the submitted details")
    public void theCreatedBookingContainsTheSubmittedDetails() {
        CreatedBooking created = api.response().as(CreatedBooking.class);
        assertThat(created.getBookingid()).as("booking id").isPositive();
        assertThat(created.getBooking()).usingRecursiveComparison().isEqualTo(api.getExpectedBooking());
        api.setBookingId(created.getBookingid());
    }

    @When("the client retrieves the booking")
    public void theClientRetrievesTheBooking() {
        api.setLastResponse(bookingService.get(api.requireBookingId()));
    }

    @When("the client retrieves the booking as XML")
    public void theClientRetrievesTheBookingAsXml() {
        api.setLastResponse(bookingService.getAsXml(api.requireBookingId()));
    }

    @Then("the response is XML containing the booking's first name")
    public void theResponseIsXmlWithFirstName() {
        String body = api.response().getBody().asString().trim();
        assertThat(body).as("XML body").startsWith("<")
                .contains("<firstname>" + api.getExpectedBooking().getFirstname() + "</firstname>");
    }

    @Then("the retrieved booking matches the created booking")
    public void theRetrievedBookingMatches() {
        assertThat(api.response().as(Booking.class)).usingRecursiveComparison().isEqualTo(api.getExpectedBooking());
    }

    /**
     * The filters return bookings that fall within the given dates: checkin on or after the checkin
     * parameter, checkout on or before the checkout parameter (verified against the live API).
     * Searching one day outside the booking's own dates keeps this scenario about "is my booking in the
     * filtered list" and independent of the exact boundary semantics.
     */
    @When("the client searches booking ids by {string}")
    public void theClientSearchesBookingIdsBy(String filter) {
        Booking booking = api.getExpectedBooking();
        Map<String, ?> query = switch (filter) {
            case "name" -> Map.of("firstname", booking.getFirstname(), "lastname", booking.getLastname());
            case "first name" -> Map.of("firstname", booking.getFirstname());
            case "last name" -> Map.of("lastname", booking.getLastname());
            case "check-in date" -> Map.of("checkin", dayBefore(booking.getBookingdates().getCheckin()));
            case "check-out date" -> Map.of("checkout", dayAfter(booking.getBookingdates().getCheckout()));
            case "check-in and check-out dates" -> Map.of(
                    "checkin", dayBefore(booking.getBookingdates().getCheckin()),
                    "checkout", dayAfter(booking.getBookingdates().getCheckout()));
            default -> throw new IllegalArgumentException("Unknown booking filter: " + filter);
        };
        api.setLastResponse(bookingService.getIds(query));
    }

    @When("the client lists all booking ids")
    public void theClientListsAllBookingIds() {
        api.setLastResponse(bookingService.getIds(Map.of()));
    }

    @When("the client searches booking ids for a guest who does not exist")
    public void theClientSearchesForAnUnknownGuest() {
        String unknownName = "NoSuchGuest" + UUID.randomUUID().toString().replace("-", "");
        api.setLastResponse(bookingService.getIds(Map.of("firstname", unknownName)));
    }

    @Then("the results are empty")
    public void theResultsAreEmpty() {
        assertThat(api.response().as(BookingId[].class)).as("booking ids returned").isEmpty();
    }

    @Then("the results include the created booking")
    public void theResultsIncludeTheCreatedBooking() {
        List<Integer> ids = Arrays.stream(api.response().as(BookingId[].class)).map(BookingId::getBookingid).toList();
        assertThat(ids).as("booking ids returned by the filter").contains(api.requireBookingId());
    }

    // ------------------------------------------------------------------ update

    @When("the client replaces the booking with new details")
    public void theClientReplacesTheBooking() {
        Booking replacement = BookingDataFactory.randomBooking();
        api.setLastResponse(bookingService.update(api.requireBookingId(), replacement, AuthMode.VALID));
        api.setExpectedBooking(replacement);
    }

    @When("the client replaces the booking with new details using Basic authentication")
    public void theClientReplacesTheBookingWithBasicAuth() {
        Booking replacement = BookingDataFactory.randomBooking();
        api.setLastResponse(bookingService.update(api.requireBookingId(), replacement, AuthMode.BASIC));
        api.setExpectedBooking(replacement);
    }

    @When("the client sends an empty partial update")
    public void theClientSendsAnEmptyPartialUpdate() {
        api.setLastResponse(bookingService.partialUpdate(api.requireBookingId(), Map.of(), AuthMode.VALID));
    }

    @When("the client updates the booking with:")
    public void theClientUpdatesTheBookingWith(Map<String, String> fields) {
        Booking.BookingBuilder expected = api.getExpectedBooking().toBuilder();
        fields.forEach((field, value) -> {
            switch (field) {
                case "firstname" -> expected.firstname(value);
                case "lastname" -> expected.lastname(value);
                case "totalprice" -> expected.totalprice(Integer.valueOf(value));
                case "depositpaid" -> expected.depositpaid(Boolean.valueOf(value));
                case "additionalneeds" -> expected.additionalneeds(value);
                default -> throw new IllegalArgumentException("Unsupported partial update field: " + field);
            }
        });
        api.setLastResponse(bookingService.partialUpdate(api.requireBookingId(), typed(fields), AuthMode.VALID));
        api.setExpectedBooking(expected.build());
    }

    @Then("the booking reflects the new details")
    public void theBookingReflectsTheNewDetails() {
        Booking expected = api.getExpectedBooking();
        assertThat(api.response().as(Booking.class)).as("update response").usingRecursiveComparison().isEqualTo(expected);
        assertThat(bookingService.get(api.requireBookingId()).as(Booking.class))
                .as("booking stored on the server")
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    // ------------------------------------------------------------------ delete

    @When("the client deletes the booking")
    public void theClientDeletesTheBooking() {
        api.setLastResponse(bookingService.delete(api.requireBookingId(), AuthMode.VALID));
    }

    @Then("the deletion is acknowledged")
    public void theDeletionIsAcknowledged() {
        assertThat(api.response().statusCode()).as("delete status").isBetween(200, 299);
    }

    @Then("the booking can no longer be retrieved")
    public void theBookingCanNoLongerBeRetrieved() {
        Response response = bookingService.get(api.requireBookingId());
        assertThat(response.statusCode()).as("status of GET after delete").isEqualTo(404);
    }

    // ------------------------------------------------------------------ helpers

    private static String dayBefore(String isoDate) {
        return LocalDate.parse(isoDate).minusDays(1).toString();
    }

    private static String dayAfter(String isoDate) {
        return LocalDate.parse(isoDate).plusDays(1).toString();
    }

    /** Converts table strings to the JSON types the API expects. */
    private static Map<String, Object> typed(Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        fields.forEach((field, value) -> body.put(field, switch (field) {
            case "totalprice" -> Integer.valueOf(value);
            case "depositpaid" -> Boolean.valueOf(value);
            default -> value;
        }));
        return body;
    }
}
