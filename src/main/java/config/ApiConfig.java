package config;

import env.Environment;
import env.EnvManagerUtil;

import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;

import static config.ConfigResolver.required;

/**
 * Immutable settings for the API under test (Restful Booker), separate from the
 * UI application's {@link ConfigReader}. Uses the same lookup precedence and the
 * same {@code app.env} environment selection.
 */
public final class ApiConfig {

    private final Environment environment;
    private final String baseUrl;
    private final String username;
    private final String password;

    private static class Holder {
        private static final ApiConfig INSTANCE = new ApiConfig(
                ConfigResolver.loadProperties(), System::getProperty, System::getenv);
    }

    public static ApiConfig getInstance() {
        return Holder.INSTANCE;
    }

    ApiConfig(Properties defaults, Function<String, String> systemProperties,
              Function<String, String> environment) {
        this.environment = EnvManagerUtil.resolveEnvironment(
                required("app.env", defaults, systemProperties, environment));

        String baseUrlKey = "api.base.url." + this.environment.name().toLowerCase(Locale.ROOT);
        String origin = ConfigResolver.origin(baseUrlKey, defaults, systemProperties, environment).toString();
        baseUrl = origin.endsWith("/") ? origin.substring(0, origin.length() - 1) : origin;

        username = required("api.username", defaults, systemProperties, environment);
        password = required("api.password", defaults, systemProperties, environment);
    }

    public Environment environment() {
        return environment;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }
}
