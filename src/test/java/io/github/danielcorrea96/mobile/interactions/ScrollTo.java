package io.github.danielcorrea96.mobile.interactions;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import org.openqa.selenium.JavascriptExecutor;

import java.util.Map;

/**
 * Hace scroll en la pantalla actual hasta que el elemento con ese accessibility id es visible.
 * Usa el comando nativo {@code mobile: scroll} del driver UiAutomator2.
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
        JavascriptExecutor driver = (JavascriptExecutor) MobileDriver.of(actor);
        driver.executeScript("mobile: scroll", Map.of(
                "strategy", "accessibility id",
                "selector", accessibilityId,
                "maxSwipes", 10));
    }
}
