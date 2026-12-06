package io.github.danielcorrea96.mobile.config;

import io.appium.java_client.android.AndroidDriver;

/** Punto único de creación del driver según {@code -Dexecution}. */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static AndroidDriver createDriver() {
        TestConfig config = TestConfig.load();
        DriverProvider provider = switch (config.execution()) {
            case LOCAL -> new LocalDriverProvider();
            case BROWSERSTACK -> new BrowserStackDriverProvider();
        };
        return provider.create(config);
    }
}
