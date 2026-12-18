package api.specs;

import api.filters.ApiLoggingFilter;
import config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds a fresh request specification for each call. Avoids RestAssured's
 * static globals so test classes can run in parallel.
 */
public final class ApiSpecs {

    // Generous timeouts: the Heroku-hosted sandbox can be slow on its first call.
    private static final int TIMEOUT_MILLIS = 30_000;

    private ApiSpecs() {
    }

    public static RequestSpecification request() {
        return request(ApiConfig.getInstance().baseUrl());
    }

    /** Uses an explicit destination without changing shared configuration. */
    public static RequestSpecification request(String baseUrl) {
        return new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                // Exactly application/json: ContentType.JSON sends a list of JSON types,
                // which Restful Booker rejects on POST /booking with 418 I'm a teapot.
                .setAccept("application/json")
                .setConfig(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TIMEOUT_MILLIS)
                        .setParam("http.socket.timeout", TIMEOUT_MILLIS)))
                .addFilter(new ApiLoggingFilter())
                .build();
    }
}
