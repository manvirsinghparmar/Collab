package basePackage.apiTests;

import api.clients.AuthApi;
import api.models.AuthRequest;
import api.models.AuthResponse;
import basePackage.base.BaseApiTest;
import hamcrestAssertion.HamcrestSoftAssertions;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

/** Postman: "Create Token". */
public class AuthApiTest extends BaseApiTest {

    private final AuthApi authApi = new AuthApi();

    @Test(description = "POST /auth returns a token for valid credentials")
    public void createToken() {
        Response response = authApi.createToken(AuthRequest.builder()
                .username(apiConfig.username())
                .password(apiConfig.password())
                .build());

        assertThat("Create token should return HTTP 200", response.statusCode(), equalTo(200));
        AuthResponse auth = response.as(AuthResponse.class);
        try (HamcrestSoftAssertions hmAssert = new HamcrestSoftAssertions()) {
            hmAssert.assertThat("A token should be returned", auth.getToken(), not(blankOrNullString()));
            hmAssert.assertThat("No failure reason should be returned", auth.getReason(), nullValue());
        }
    }
}
