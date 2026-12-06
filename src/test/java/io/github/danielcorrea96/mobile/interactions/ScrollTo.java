package io.github.danielcorrea96.mobile.interactions;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import io.appium.java_client.AppiumBy;
import io.github.danielcorrea96.mobile.config.TestConfig;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.time.Duration;
import java.util.Map;

/**
 * Hace scroll en la pantalla actual hasta que el elemento con ese accessibility id es visible.
 * Usa el comando nativo {@code mobile: scroll} del driver UiAutomator2. Si el elemento ya está
 * en pantalla no hace nada (en pantallas grandes la lista puede no ser desplazable).
 */
public class ScrollTo implements Interaction {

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
        ((JavascriptExecutor) driver).executeScript("mobile: scroll", Map.of(
                "strategy", "accessibility id",
                "selector", accessibilityId,
                "maxSwipes", 10));
    }

    private boolean isAlreadyVisible(WebDriver driver) {
        Duration implicitWait = TestConfig.load().implicitWait();
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        try {
            return !driver.findElements(AppiumBy.accessibilityId(accessibilityId)).isEmpty();
        } finally {
            driver.manage().timeouts().implicitlyWait(implicitWait);
        }
    }
}
