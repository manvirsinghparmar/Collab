package api.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import utilities.FrameworkLogger;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Sends every request/response through {@link FrameworkLogger}, so API calls reach
 * the console and framework.log with the test's logging context. Request and
 * response lines are logged at INFO; bodies at DEBUG
 * ({@code -Dframework.logging.level=debug}). Secrets are masked.
 */
public class ApiLoggingFilter implements Filter {

    private static final String MASK = "****";
    private static final Pattern SECRET_JSON_FIELD =
            Pattern.compile("(\"(?:password|token)\"\\s*:\\s*\")[^\"]*(\")");

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        FrameworkLogger.stepInfo("API request: " + request.getMethod() + " " + request.getURI()
                + credentialsSummary(request));
        String requestBody = bodyText(request.getBody());
        if (requestBody != null) {
            FrameworkLogger.debugInfo("API request body: " + mask(requestBody));
        }

        Response response = context.next(request, responseSpec);

        FrameworkLogger.stepInfo("API response: " + response.getStatusLine()
                + " (" + response.getTime() + " ms)");
        String responseBody = response.getBody().asString();
        if (responseBody != null && !responseBody.isEmpty()) {
            FrameworkLogger.debugInfo("API response body: " + mask(responseBody));
        }
        return response;
    }

    // Names which credentials were sent without logging their values.
    private static String credentialsSummary(FilterableRequestSpecification request) {
        StringBuilder summary = new StringBuilder();
        if (request.getCookies().hasCookieWithName("token")) {
            summary.append(" [cookie token=").append(MASK).append(']');
        }
        if (request.getHeaders().hasHeaderWithName("Authorization")) {
            summary.append(" [Authorization=").append(MASK).append(']');
        }
        return summary.toString();
    }

    private static String bodyText(Object body) {
        if (body == null) {
            return null;
        }
        if (body instanceof byte[]) {
            return new String((byte[]) body, StandardCharsets.UTF_8);
        }
        return body.toString();
    }

    static String mask(String text) {
        return SECRET_JSON_FIELD.matcher(text).replaceAll("$1" + MASK + "$2");
    }
}
