package io.github.danielcorrea96.mobile.interactions;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import io.appium.java_client.AppiumBy;
import io.github.danielcorrea96.mobile.config.TestConfig;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import java.time.Duration;
import java.util.Map;

/**
 * Hace scroll en la pantalla actual hasta que el elemento con ese accessibility id es visible.
 * Usa el comando nativo {@code mobile: scroll} del driver UiAutomator2. Si el elemento ya está
 * en pantalla no hace nada (en pantallas grandes la lista puede no ser desplazable).
 */
public class ScrollTo implements Interaction {

    private static final Duration VISIBILITY_TIMEOUT = Duration.ofSeconds(2);

    private final String accessibilityId;

    public ScrollTo(String accessibilityId) {
        this.accessibilityId = accessibilityId;
    }

    public static ScrollTo theOption(String accessibilityId) {
        return Tasks.instrumented(ScrollTo.class, accessibilityId);
    }

    @Override
    @Step("{0} hace scroll hasta '#accessibilityId'")
    public <T extends Actor> void performAs(T actor) {
        WebDriver driver = MobileDriver.of(actor);
        if (isAlreadyVisible(driver)) {
            return;
        }
        try {
            ((JavascriptExecutor) driver).executeScript("mobile: scroll", Map.of(
                    "strategy", "accessibility id",
                    "selector", accessibilityId,
                    "maxSwipes", 10));
        } catch (WebDriverException noScrollableList) {
            // Sin lista desplazable en pantalla: si el elemento no aparece, el Click siguiente
            // fallará con un NoSuchElementException claro.
        }
    }

    private boolean isAlreadyVisible(WebDriver driver) {
        // Espera corta: da tiempo a que la pantalla nueva termine de pintarse tras el click anterior.
        Duration implicitWait = TestConfig.load().implicitWait();
        driver.manage().timeouts().implicitlyWait(VISIBILITY_TIMEOUT);
        try {
            return !driver.findElements(AppiumBy.accessibilityId(accessibilityId)).isEmpty();
        } finally {
            driver.manage().timeouts().implicitlyWait(implicitWait);
        }
    }
}
