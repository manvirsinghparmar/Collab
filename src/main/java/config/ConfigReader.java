package config;

import env.Environment;
import env.EnvManagerUtil;

import java.net.URI;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;

import static config.ConfigResolver.invalid;
import static config.ConfigResolver.parseUri;
import static config.ConfigResolver.required;

public final class ConfigReader {

    private final Environment environment;
    private final String loginUrl;
    private final String dashboardUrl;
    private final String username;
    private final String password;

    private static class Holder {
        private static final ConfigReader INSTANCE = new ConfigReader(
                ConfigResolver.loadProperties(), System::getProperty, System::getenv);
    }

    public static ConfigReader getInstance() {
        return Holder.INSTANCE;
    }

    // Separate resolution from file loading so validation can run without a browser.
    ConfigReader(Properties defaults, Function<String, String> systemProperties,
                 Function<String, String> environment) {
        this.environment = EnvManagerUtil.resolveEnvironment(
                required("app.env", defaults, systemProperties, environment));

        String baseUrlKey = "app.base.url." + this.environment.name().toLowerCase(Locale.ROOT);
        URI base = ConfigResolver.origin(baseUrlKey, defaults, systemProperties, environment);

        loginUrl = pageUrl(base, "app.login.path", defaults, systemProperties, environment);
        dashboardUrl = pageUrl(base, "app.dashboard.path", defaults, systemProperties, environment);
        username = required("login.username", defaults, systemProperties, environment);
        password = required("login.password", defaults, systemProperties, environment);
    }

    private static String pageUrl(URI base, String key, Properties defaults,
                                  Function<String, String> systemProperties,
                                  Function<String, String> environment) {
        URI path = parseUri(key, required(key, defaults, systemProperties, environment).trim());
        if (path.isAbsolute() || path.getRawAuthority() != null
                || path.getRawPath() == null || !path.getRawPath().startsWith("/")
                || path.getRawQuery() != null || path.getRawFragment() != null) {
            throw invalid(key, "expected a path starting with / without a host, query, or fragment");
        }
        return base.resolve(path).toString();
    }

    public Environment environment() {
        return environment;
    }

    public String loginUrl() {
        return loginUrl;
    }

    public String dashboardUrl() {
        return dashboardUrl;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }
}
