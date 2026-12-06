package io.github.danielcorrea96.mobile.interactions;

import io.appium.java_client.HidesKeyboard;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

/** Oculta el teclado en pantalla si está abierto. */
public class HideKeyboard implements Interaction {

    public static HideKeyboard ifVisible() {
        return Tasks.instrumented(HideKeyboard.class);
    }

    @Override
    @Step("{0} oculta el teclado")
    public <T extends Actor> void performAs(T actor) {
        WebDriver driver = MobileDriver.of(actor);
        if (driver instanceof HidesKeyboard keyboard) {
            try {
                keyboard.hideKeyboard();
            } catch (WebDriverException ignored) {
                // El teclado ya estaba oculto: no es un error.
            }
        }
    }
}
