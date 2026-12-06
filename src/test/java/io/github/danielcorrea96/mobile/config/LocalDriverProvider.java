package io.github.danielcorrea96.mobile.config;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

/** Ejecución local: servidor Appium en localhost y un emulador o dispositivo conectado por adb. */
public class LocalDriverProvider implements DriverProvider {

    @Override
    public AndroidDriver create(TestConfig config) {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(config.platformName())
                .setAutomationName(config.automationName())
                .setDeviceName(config.deviceName())
                .setAutoGrantPermissions(config.autoGrantPermissions())
                .setNoReset(config.noReset())
                .setNewCommandTimeout(config.newCommandTimeout());

        if (!config.platformVersion().isBlank()) {
            options.setPlatformVersion(config.platformVersion());
        }

        String app = config.app();
        if (!app.isBlank()) {
            Path apk = Path.of(app);
            if (!Files.exists(apk)) {
                throw new IllegalStateException("No existe el APK '" + app
                        + "'. Descárgalo con ./scripts/download-app.sh o pasa -Dapp=<ruta>.");
            }
            options.setApp(apk.toAbsolutePath().toString());
        }
        if (!config.appPackage().isBlank()) {
            options.setAppPackage(config.appPackage());
        }
        if (!config.appActivity().isBlank()) {
            options.setAppActivity(config.appActivity());
        }

        try {
            AndroidDriver driver = new AndroidDriver(URI.create(config.hubUrl()).toURL(), options);
            driver.manage().timeouts().implicitlyWait(config.implicitWait());
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("hub.url inválida: " + config.hubUrl(), e);
        }
    }
}
