package com.group42.common.support;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;

public class Hooks {

    private final TestContext context;
    private final TestData data;

    public Hooks(TestContext context, TestData data) {
        this.context = context;
        this.data = data;
    }

    @After
    public void finish(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                attachEvidence(scenario);
            }
            data.cleanUp();
        } finally {
            context.close();
        }
    }

    private void attachEvidence(Scenario scenario) {
        if (context.browserOpened()) {
            scenario.attach(context.page().screenshot(), "image/png", "Screenshot");
        } else if (context.api().lastResponse() != null) {
            scenario.attach(context.api().lastResponse().body(), "application/json", "Last API response");
        }
    }
}
