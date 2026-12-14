package basePackage.support;

import api.clients.AuthApi;
import api.clients.BookingApi;
import api.models.Booking;
import api.models.BookingDates;
import api.models.CreateBookingResponse;
import io.restassured.response.Response;
import utilities.FrameworkLogger;

import java.time.LocalDate;
import java.util.UUID;

/**
 * One generated booking per test. Only this booking may be cleaned up: close()
 * deletes it only while its names still match, because the public sandbox is
 * reset regularly and an id can later belong to someone else's booking.
 */
public final class BookingFixture implements AutoCloseable {

    private final BookingApi bookingApi = new BookingApi();
    private final Booking booking = uniqueBooking();
    private Integer bookingId;
    private String firstname = booking.getFirstname();
    private String lastname = booking.getLastname();

    /** A complete booking with unique names and future dates. */
    public static Booking uniqueBooking() {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        LocalDate checkin = LocalDate.now().plusDays(30);
        return Booking.builder()
                .firstname("Api" + suffix.substring(0, 8))
                .lastname("Run" + suffix.substring(8, 20))
                .totalprice(111)
                .depositpaid(true)
                .bookingdates(BookingDates.builder()
                        .checkin(checkin.toString())
                        .checkout(checkin.plusDays(3).toString())
                        .build())
                .additionalneeds("Breakfast")
                .build();
    }

    /** Sends POST /booking and remembers the id when it succeeds. */
    public Response create() {
        Response response = bookingApi.create(booking);
        if (response.statusCode() == 200) {
            bookingId = response.as(CreateBookingResponse.class).getBookingid();
            FrameworkLogger.stepInfo("Created API booking " + bookingId);
        }
        return response;
    }

    /** The booking as it was sent on creation. */
    public Booking booking() {
        return booking;
    }

    public int id() {
        if (bookingId == null) {
            throw new IllegalStateException("The booking has not been created.");
        }
        return bookingId;
    }

    /** Keeps the cleanup identity in step after a successful PUT or PATCH. */
    public void renamed(String firstname, String lastname) {
        this.firstname = firstname;
        this.lastname = lastname;
    }

    /** Call after the test itself deleted the booking. */
    public void markDeleted() {
        bookingId = null;
    }

    @Override
    public void close() {
        if (bookingId == null) {
            return;
        }
        int id = bookingId;
        Response current = bookingApi.get(id);
        if (current.statusCode() == 404) {
            FrameworkLogger.stepInfo("API booking " + id + " is already gone; nothing to clean up.");
            bookingId = null;
            return;
        }
        Booking stored = current.statusCode() == 200 ? current.as(Booking.class) : null;
        if (stored == null || !firstname.equals(stored.getFirstname()) || !lastname.equals(stored.getLastname())) {
            FrameworkLogger.warn("Not deleting API booking " + id + ": it no longer matches this test's booking"
                    + " (HTTP " + current.statusCode() + ").");
            return;
        }
        Response deleted = bookingApi.delete(id, new AuthApi().token());
        if (deleted.statusCode() == 201) {
            bookingId = null;
            FrameworkLogger.stepInfo("Deleted API booking " + id);
        } else {
            FrameworkLogger.warn("Could not delete API booking " + id + " (HTTP " + deleted.statusCode() + ").");
        }
    }
}
