package basePackage.base;

import config.ApiConfig;
import env.Environment;
import listeners.CustomExecutionListener;
import listeners.EventReportListener;
import org.testng.annotations.Listeners;

/**
 * Base class for API tests. Shares the UI framework's logging and reporting
 * listeners, but no browser and no UI application configuration.
 */
@Listeners({CustomExecutionListener.class, EventReportListener.class})
public class BaseApiTest {

    protected final ApiConfig apiConfig = ApiConfig.getInstance();

    // Reports the configured environment of this run.
    protected Environment getEnvironment() {
        return apiConfig.environment();
    }
}
