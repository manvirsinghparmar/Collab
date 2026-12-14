package config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;

/**
 * Shared lookup and validation for configuration readers.
 *
 * <p>Precedence is JVM system property, then environment variable (uppercase,
 * dots replaced by underscores), then {@code config.properties}.
 */
final class ConfigResolver {

    private ConfigResolver() {
    }

    static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ConfigResolver.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing config.properties on the classpath");
            }
            properties.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read config.properties", e);
        }
    }

    static String required(String key, Properties defaults,
                           Function<String, String> systemProperties,
                           Function<String, String> environment) {
        String value = systemProperties.apply(key);
        if (value == null) {
            value = environment.apply(key.replace('.', '_').toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = defaults.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw invalid(key, "a nonblank value is required");
        }
        return value;
    }

    // An absolute HTTP(S) URL containing only the host and optional port.
    static URI origin(String key, Properties defaults,
                      Function<String, String> systemProperties,
                      Function<String, String> environment) {
        URI base = parseUri(key, required(key, defaults, systemProperties, environment).trim());
        if (!("https".equalsIgnoreCase(base.getScheme()) || "http".equalsIgnoreCase(base.getScheme()))
                || base.getHost() == null || base.getRawUserInfo() != null
                || base.getRawQuery() != null || base.getRawFragment() != null
                || !(base.getRawPath().isEmpty() || base.getRawPath().equals("/"))) {
            throw invalid(key, "expected an absolute HTTP(S) URL containing only the host and optional port");
        }
        return base;
    }

    static URI parseUri(String key, String value) {
        try {
            return new URI(value);
        } catch (URISyntaxException e) {
            // Do not attach the exception: its message can contain the supplied value.
            throw invalid(key, "invalid URL or path syntax");
        }
    }

    static IllegalArgumentException invalid(String key, String reason) {
        return new IllegalArgumentException("Invalid configuration '" + key + "': " + reason);
    }
}
