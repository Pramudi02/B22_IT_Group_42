package com.group42.common.support;

import com.group42.common.api.ApiClient;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.util.Map;

/** Everything one scenario shares between its step classes. Cucumber creates a new one per scenario. */
public class TestContext {

    private final Playwright playwright;
    private final APIRequestContext request;
    private final ApiClient api;
    private Page page;

    public TestContext() {
        // the tests use the installed Chrome, so Playwright's own browsers are not downloaded
        playwright = Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        request = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl()));
        api = newApiClient();
    }

    /** API client for the requests that a scenario tests. */
    public ApiClient api() {
        return api;
    }

    /** Separate API client with its own token, for preparing data. */
    public ApiClient newApiClient() {
        return new ApiClient(request);
    }

    /** Opens the browser on first use, so API scenarios never start one. */
    public Page page() {
        if (page == null) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setChannel(Config.get("browser.channel"))
                    .setHeadless(Config.headless())
                    .setSlowMo(Double.parseDouble(Config.get("slow.motion.ms"))));
            page = browser.newPage(new Browser.NewPageOptions()
                    .setBaseURL(Config.baseUrl())
                    .setViewportSize(1280, 800));
            page.setDefaultTimeout(Config.timeout());
        }
        return page;
    }

    public boolean browserOpened() {
        return page != null;
    }

    public void close() {
        playwright.close();
    }
}
