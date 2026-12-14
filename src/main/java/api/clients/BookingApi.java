package api.clients;

import api.models.Booking;
import api.specs.ApiSpecs;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Restful Booker booking endpoints. Methods send requests and return the raw
 * {@link Response}; assertions belong in tests. Changes need a token from
 * {@link AuthApi#token()}, sent as the {@code token} cookie.
 */
public class BookingApi {

    private static final String BOOKINGS = "/booking";
    private static final String BOOKING = "/booking/{id}";
    private static final String TOKEN_COOKIE = "token";

    public Response getAllIds() {
        return given().spec(ApiSpecs.request())
                .when()
                .get(BOOKINGS);
    }

    public Response create(Booking booking) {
        return given().spec(ApiSpecs.request())
                .body(booking)
                .when()
                .post(BOOKINGS);
    }

    public Response get(int id) {
        return given().spec(ApiSpecs.request())
                .pathParam("id", id)
                .when()
                .get(BOOKING);
    }

    public Response update(int id, Booking booking, String token) {
        return given().spec(ApiSpecs.request())
                .cookie(TOKEN_COOKIE, token)
                .pathParam("id", id)
                .body(booking)
                .when()
                .put(BOOKING);
    }

    // Only the fields set on the booking are sent.
    public Response partialUpdate(int id, Booking changes, String token) {
        return given().spec(ApiSpecs.request())
                .cookie(TOKEN_COOKIE, token)
                .pathParam("id", id)
                .body(changes)
                .when()
                .patch(BOOKING);
    }

    // Restful Booker answers 201 Created on a successful delete.
    public Response delete(int id, String token) {
        return given().spec(ApiSpecs.request())
                .cookie(TOKEN_COOKIE, token)
                .pathParam("id", id)
                .when()
                .delete(BOOKING);
    }
}
