package io.github.nihattekiner.framework.api.data;

import java.time.LocalDate;

import io.github.nihattekiner.framework.api.models.Booking;
import io.github.nihattekiner.framework.api.models.BookingDates;
import net.datafaker.Faker;

/**
 * Builds realistic, unique booking payloads.
 *
 * <p>restful-booker is shared and reset periodically, so every scenario creates its own data instead
 * of depending on records that may have been deleted. Faker is not guaranteed to be thread-safe,
 * hence one instance per thread.
 */
public final class BookingDataFactory {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);

    private BookingDataFactory() {
    }

    public static Booking randomBooking() {
        Faker faker = FAKER.get();
        LocalDate checkin = LocalDate.now().plusDays(faker.number().numberBetween(30, 180));
        LocalDate checkout = checkin.plusDays(faker.number().numberBetween(1, 14));
        return Booking.builder()
                .firstname(faker.name().firstName())
                .lastname(faker.name().lastName())
                .totalprice(faker.number().numberBetween(50, 2000))
                .depositpaid(faker.bool().bool())
                .bookingdates(new BookingDates(checkin.toString(), checkout.toString()))
                .additionalneeds(faker.options().option("Breakfast", "Late checkout", "Airport transfer", "Extra pillow"))
                .build();
    }
}
