# API response mocking with WireMock

WireMock runs a local HTTP server that returns responses defined by test stubs.
The mocked suite exercises the real `BookingApi` client and REST Assured request
setup without calling Restful Booker or opening a browser. It checks client
behavior; the existing `testng-api.xml` suite checks the live sandbox.

## Run the mocked suite

Use the project's JDK 11 and Maven setup, then run from the repository root:

```powershell
mvn test-compile
mvn "-Dtestng.suite=testng-api-mock.xml" test
```

Maven needs dependency downloads on the first run. Test HTTP traffic stays local.
The existing `BaseApiTest` still loads and validates `ApiConfig`, so the normal
configuration requirements apply even though the configured API host is not used.
Results and HTML reports use the framework's existing listeners and artifact paths.
Neither the default suite nor the live API suite includes the mocked tests.

## Integration points

- `ApiSpecs.request()` delegates to `request(ApiConfig.getInstance().baseUrl())`.
  The explicit-URL overload keeps the same JSON content type, exact
  `Accept: application/json`, timeouts and masked logging filter.
- `new BookingApi()` and `new AuthApi()` keep the configured live destination.
  Their String constructors accept an explicit destination for that client only.
- `BaseMockApiTest`, under `src/test/java/basePackage/support`, extends
  `BaseApiTest` to inherit reporting. It starts a server on a dynamic port before
  each method and stops it with `@AfterMethod(alwaysRun = true)`, including after
  setup or test failures.
- WireMock is a test-scoped dependency. No WireMock types are used in framework
  production sources.

## Included scenario

`BookingApiMockTest.getBookingById` registers `GET /booking/101`, requiring the
exact JSON Accept header. It returns HTTP 200 and the independent JSON fixture
`src/test/resources/wiremock/__files/booking.json`.

The test calls `new BookingApi(wireMock.baseUrl()).get(101)`, hard-asserts the
status, compares the deserialized `Booking` with the expected model using
`hmAssert`, and verifies exactly one matching GET request. The fixed id and dates
exist only in this stub; there is no live record or date validation involved.

## Adding approved scenarios

Extend `BaseMockApiTest` and register stubs with the instance API
`wireMock.stubFor(...)`. Files supplied with `withBodyFile(...)` are relative to
the `wiremock/__files` resource directory. Pass `wireMock.baseUrl()` to every
client used in the scenario, including authentication clients.

Do not set system properties, REST Assured globals or WireMock's static client
destination during a test. The API configuration is immutable, and shared global
destinations would allow parallel tests to interfere with one another. The server
is held on each test instance, so use sequential execution or class-level
parallelism rather than method-level parallelism.

Stubs return only the behavior explicitly registered. A successful POST does not
automatically create a booking for later GET or DELETE requests. Authentication,
updates and cleanup interactions must each be stubbed when needed; do not use
`BookingFixture`, which creates clients targeting the configured live API.

Possible later scenarios include missing bookings, service errors and malformed
responses. Timeout scenarios must account for the current 30-second request
timeout. Add scenarios only after review, and list new classes explicitly in the
mock suite.

WireMock references: [Java lifecycle](https://wiremock.org/docs/java-usage/),
[stubbing](https://wiremock.org/docs/stubbing/) and
[request verification](https://wiremock.org/docs/verifying/).
