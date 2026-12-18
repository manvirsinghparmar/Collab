package basePackage.support;

import basePackage.base.BaseApiTest;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/**
 * One local mock server per test method. Use class-level parallelism, as with
 * the other API tests; server state is held on the test class instance.
 */
public abstract class BaseMockApiTest extends BaseApiTest {

    protected WireMockServer wireMock;

    @BeforeMethod(alwaysRun = true)
    public void startMockServer() {
        wireMock = new WireMockServer(options()
                .dynamicPort()
                .usingFilesUnderClasspath("wiremock"));
        wireMock.start();
    }

    @AfterMethod(alwaysRun = true)
    public void stopMockServer() {
        if (wireMock != null) {
            try {
                wireMock.stop();
            } finally {
                wireMock = null;
            }
        }
    }
}
