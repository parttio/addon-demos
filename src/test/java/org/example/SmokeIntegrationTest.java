package org.example;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.vaadin.flow.router.RouteData;
import com.vaadin.flow.server.VaadinServletContext;
import com.vaadin.flow.server.startup.ApplicationRouteRegistry;
import in.virit.mopo.Mopo;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.context.WebApplicationContext;

import java.util.stream.Stream;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Opens every view of the app in a browser and fails if any of them logs
 * client side errors (JS exceptions or console errors). The views are listed
 * from Vaadin's route registry, so new demos are covered automatically.
 * <p>
 * Runs in production mode, so it uses the same frontend bundle as the
 * packaged app and catches e.g. JS modules missing from the bundle.
 * <p>
 * Excluded from the default build, run with: {@code mvn verify -PallTests}
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "vaadin.productionMode=true")
class SmokeIntegrationTest {

    static Playwright playwright;
    static Browser browser;

    @LocalServerPort
    int port;

    @Autowired
    WebApplicationContext webApplicationContext;

    @BeforeAll
    static void startBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void closeBrowser() {
        playwright.close();
    }

    @TestFactory
    Stream<DynamicTest> everyViewOpensWithoutClientSideErrors() {
        return ApplicationRouteRegistry.getInstance(new VaadinServletContext(webApplicationContext.getServletContext()))
                .getRegisteredRoutes().stream()
                .map(RouteData::getTemplate)
                // views that require route parameters can't be opened blindly
                .filter(template -> !template.contains(":"))
                .sorted()
                .map(route -> dynamicTest("/" + route, () -> openView(route)));
    }

    private void openView(String route) {
        try (BrowserContext context = browser.newContext()) {
            Page page = context.newPage();
            Mopo mopo = new Mopo(page);
            mopo.trackClientSideErrors();
            page.navigate("http://localhost:%d/%s".formatted(port, route));
            mopo.waitForConnectionToSettle();
            mopo.failOnClientSideErrors();
        }
    }
}
