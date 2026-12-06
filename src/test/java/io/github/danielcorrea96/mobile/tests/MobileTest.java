package io.github.danielcorrea96.mobile.tests;

import io.appium.java_client.android.AndroidDriver;
import io.github.danielcorrea96.mobile.config.DriverFactory;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.thucydides.core.webdriver.ThucydidesWebDriverSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Base de los tests end-to-end: crea una sesión de Appium por test y se la da al actor.
 * Los tests con la etiqueta {@code android} se ejecutan con {@code ./gradlew androidTest}.
 */
@Tag("android")
@ExtendWith(SerenityJUnit5Extension.class)
abstract class MobileTest {

    protected AndroidDriver driver;
    protected Actor tester;

    @BeforeEach
    void startSession() {
        driver = DriverFactory.createDriver();
        // Serenity usa este driver para las capturas de pantalla del informe.
        ThucydidesWebDriverSupport.useDriver(driver);
        tester = Actor.named("Tester").whoCan(BrowseTheWeb.with(driver));
    }

    @AfterEach
    void endSession() {
        if (driver != null) {
            driver.quit();
        }
    }
}
