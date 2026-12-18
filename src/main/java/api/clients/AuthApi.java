package api.clients;

import api.models.AuthRequest;
import api.models.AuthResponse;
import api.specs.ApiSpecs;
import config.ApiConfig;
import io.restassured.response.Response;

import java.util.Objects;

import static io.restassured.RestAssured.given;

/** Restful Booker authentication: POST /auth. */
public class AuthApi {

    private static final String AUTH = "/auth";

    private final String baseUrl;

    public AuthApi() {
        this(ApiConfig.getInstance().baseUrl());
    }

    /** Targets a specific server, such as a per-test WireMock instance. */
    public AuthApi(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    public Response createToken(AuthRequest credentials) {
        return given().spec(ApiSpecs.request(baseUrl))
                .body(credentials)
                .when()
                .post(AUTH);
    }

    /**
     * Returns a token for the configured credentials. The API answers 200 even for
     * bad credentials, so success is judged by the presence of a token.
     */
    public String token() {
        ApiConfig config = ApiConfig.getInstance();
        Response response = createToken(AuthRequest.builder()
                .username(config.username())
                .password(config.password())
                .build());
        AuthResponse auth = response.as(AuthResponse.class);
        if (response.statusCode() != 200 || auth.getToken() == null || auth.getToken().isBlank()) {
            throw new IllegalStateException("Could not create an API token (HTTP " + response.statusCode()
                    + (auth.getReason() == null ? "" : ", reason: " + auth.getReason()) + ")");
        }
        return auth.getToken();
    }
}
