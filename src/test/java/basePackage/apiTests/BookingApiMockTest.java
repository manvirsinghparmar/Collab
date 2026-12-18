package basePackage.apiTests;

import api.clients.BookingApi;
import api.models.Booking;
import api.models.BookingDates;
import basePackage.support.BaseMockApiTest;
import hamcrestAssertion.HamcrestSoftAssertions;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/** Client behavior against controlled responses, separate from the live API suite. */
public class BookingApiMockTest extends BaseMockApiTest {

    @Test(description = "GET /booking/{id} sends the JSON Accept header and deserializes a stubbed booking")
    public void getBookingById() {
        // This id exists only in this test's mock server; no live record is used.
        int id = 101;
        String path = "/booking/" + id;
        wireMock.stubFor(get(urlEqualTo(path))
                .withHeader("Accept", equalTo("application/json"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("booking.json")));

        Response response = new BookingApi(wireMock.baseUrl()).get(id);

        assertThat("Get booking should return HTTP 200", response.statusCode(), is(200));
        Booking expected = Booking.builder()
                .firstname("Mock")
                .lastname("Guest")
                .totalprice(150)
                .depositpaid(true)
                .bookingdates(BookingDates.builder()
                        .checkin("2026-12-20")
                        .checkout("2026-12-22")
                        .build())
                .additionalneeds("Breakfast")
                .build();
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("The response should deserialize into the expected booking",
                    response.as(Booking.class), is(expected));
        }

        wireMock.verify(1, getRequestedFor(urlEqualTo(path))
                .withHeader("Accept", equalTo("application/json")));
    }
}
