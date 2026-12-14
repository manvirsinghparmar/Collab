package basePackage.apiTests;

import api.clients.AuthApi;
import api.clients.BookingApi;
import api.models.Booking;
import api.models.BookingId;
import api.models.CreateBookingResponse;
import basePackage.base.BaseApiTest;
import basePackage.support.BookingFixture;
import hamcrestAssertion.HamcrestSoftAssertions;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Postman: "Get All Ids", "Create Booking", "Get Booking ID info",
 * "Update Booking id", "Patch" and "Delete". Each test works on its own
 * generated booking instead of the collection's fixed ids.
 */
public class BookingApiTest extends BaseApiTest {

    private BookingApi bookingApi;
    private AuthApi authApi;
    private BookingFixture booking;

    @BeforeMethod
    public void setUp() {
        bookingApi = new BookingApi();
        authApi = new AuthApi();
        booking = new BookingFixture();
    }

    @Test(description = "GET /booking includes a newly created booking id")
    public void getAllBookingIds() {
        int id = createTestBooking();

        Response response = bookingApi.getAllIds();

        assertThat("Get all ids should return HTTP 200", response.statusCode(), equalTo(200));
        List<Integer> ids = Arrays.stream(response.as(BookingId[].class))
                .map(BookingId::getBookingid)
                .collect(Collectors.toList());
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("The created booking id should be listed", ids, hasItem(id));
        }
    }

    @Test(description = "POST /booking creates a booking and echoes it back")
    public void createBooking() {
        Response response = booking.create();

        assertThat("Create booking should return HTTP 200", response.statusCode(), equalTo(200));
        CreateBookingResponse created = response.as(CreateBookingResponse.class);
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("A booking id should be returned", created.getBookingid(), notNullValue());
            hmAssert.assertThat("The booking id should be positive", created.getBookingid(), greaterThan(0));
            hmAssert.assertThat("The returned booking should match the request",
                    created.getBooking(), equalTo(booking.booking()));
        }
    }

    @Test(description = "GET /booking/{id} returns the created booking")
    public void getBookingById() {
        int id = createTestBooking();

        Response response = bookingApi.get(id);

        assertThat("Get booking should return HTTP 200", response.statusCode(), equalTo(200));
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("The stored booking should match the created one",
                    response.as(Booking.class), equalTo(booking.booking()));
        }
    }

    @Test(description = "PUT /booking/{id} replaces every field of the booking")
    public void updateBooking() {
        int id = createTestBooking();
        Booking updated = BookingFixture.uniqueBooking().toBuilder()
                .totalprice(222)
                .depositpaid(false)
                .additionalneeds("Late checkout")
                .build();

        Response response = bookingApi.update(id, updated, authApi.token());
        if (response.statusCode() == 200) {
            booking.renamed(updated.getFirstname(), updated.getLastname());
        }

        assertThat("Update booking should return HTTP 200", response.statusCode(), equalTo(200));
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("The response should contain the updated booking",
                    response.as(Booking.class), equalTo(updated));
            hmAssert.assertThat("The stored booking should be updated",
                    bookingApi.get(id).as(Booking.class), equalTo(updated));
        }
    }

    @Test(description = "PATCH /booking/{id} changes only the fields sent")
    public void partialUpdateBooking() {
        int id = createTestBooking();
        Booking newNames = BookingFixture.uniqueBooking();
        Booking changes = Booking.builder()
                .firstname(newNames.getFirstname())
                .lastname(newNames.getLastname())
                .build();

        Response response = bookingApi.partialUpdate(id, changes, authApi.token());
        if (response.statusCode() == 200) {
            booking.renamed(changes.getFirstname(), changes.getLastname());
        }

        assertThat("Partial update should return HTTP 200", response.statusCode(), equalTo(200));
        Booking expected = booking.booking().toBuilder()
                .firstname(changes.getFirstname())
                .lastname(changes.getLastname())
                .build();
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("Only the names should change", response.as(Booking.class), equalTo(expected));
        }
    }

    @Test(description = "DELETE /booking/{id} removes the booking")
    public void deleteBooking() {
        int id = createTestBooking();

        Response response = bookingApi.delete(id, authApi.token());
        if (response.statusCode() == 201) {
            booking.markDeleted();
        }

        // Restful Booker answers 201 Created on a successful delete.
        assertThat("Delete booking should return HTTP 201", response.statusCode(), equalTo(201));
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("The deleted booking should no longer be found",
                    bookingApi.get(id).statusCode(), equalTo(404));
        }
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        booking.close();
    }

    // Prerequisite for tests that need an existing booking.
    private int createTestBooking() {
        Response response = booking.create();
        assertThat("Creating the test booking should return HTTP 200", response.statusCode(), equalTo(200));
        return booking.id();
    }
}
