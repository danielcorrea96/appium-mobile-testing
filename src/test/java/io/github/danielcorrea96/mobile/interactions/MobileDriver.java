package io.github.danielcorrea96.mobile.interactions;

import net.thucydides.core.webdriver.WebDriverFacade;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.WebDriver;

/** Devuelve el driver de Appium real del actor (sin el proxy de Serenity). */
public final class MobileDriver {

    private MobileDriver() {
    }

    public static WebDriver of(Actor actor) {
        WebDriver driver = BrowseTheWeb.as(actor).getDriver();
        if (driver instanceof WebDriverFacade facade) {
            return facade.getProxiedDriver();
        }
        return driver;
    }
}
