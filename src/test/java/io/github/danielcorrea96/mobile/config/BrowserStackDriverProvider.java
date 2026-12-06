package io.github.danielcorrea96.mobile.config;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Ejecución en BrowserStack App Automate.
 *
 * <p>Requiere {@code BROWSERSTACK_USERNAME} y {@code BROWSERSTACK_ACCESS_KEY} (variables de entorno)
 * y {@code app}: el {@code bs://...} o el custom_id devuelto al subir el APK.
 */
public class BrowserStackDriverProvider implements DriverProvider {

    static final String DEFAULT_HUB = "https://hub.browserstack.com/wd/hub";

    @Override
    public AndroidDriver create(TestConfig config) {
        String user = config.browserStackUser();
        String key = config.browserStackKey();
        if (isBlank(user) || isBlank(key)) {
            throw new IllegalStateException("Faltan credenciales de BrowserStack: define "
                    + "BROWSERSTACK_USERNAME y BROWSERSTACK_ACCESS_KEY como variables de entorno.");
        }
        if (config.app().isBlank()) {
            throw new IllegalStateException("En BrowserStack 'app' debe ser bs://<hash> o un custom_id. "
                    + "Súbelo con ./scripts/upload-browserstack.sh");
        }

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(config.platformName())
                .setAutomationName(config.automationName())
                .setDeviceName(config.deviceName())
                .setApp(config.app())
                .setAutoGrantPermissions(config.autoGrantPermissions())
                .setNoReset(config.noReset())
                .setNewCommandTimeout(config.newCommandTimeout());
        if (!config.platformVersion().isBlank()) {
            options.setPlatformVersion(config.platformVersion());
        }

        Map<String, Object> bstack = new HashMap<>();
        bstack.put("userName", user);
        bstack.put("accessKey", key);
        bstack.put("projectName", config.bsProjectName());
        bstack.put("buildName", config.bsBuildName());
        bstack.put("sessionName", config.bsSessionName());
        bstack.put("debug", true);
        bstack.put("networkLogs", true);
        if (!config.bsAppiumVersion().isBlank()) {
            bstack.put("appiumVersion", config.bsAppiumVersion());
        }
        options.setCapability("bstack:options", bstack);

        String hub = config.hubUrl();
        if (!hub.contains("browserstack.com")) {
            hub = DEFAULT_HUB;
        }
        try {
            AndroidDriver driver = new AndroidDriver(URI.create(hub).toURL(), options);
            driver.manage().timeouts().implicitlyWait(config.implicitWait());
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("hub.url inválida: " + hub, e);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
