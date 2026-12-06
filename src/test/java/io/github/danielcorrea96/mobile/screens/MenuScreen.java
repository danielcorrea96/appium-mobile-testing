package io.github.danielcorrea96.mobile.screens;

import io.appium.java_client.AppiumBy;
import net.serenitybdd.screenplay.targets.Target;

/** Listas de menú de ApiDemos: cada opción se localiza por su accessibility id (content-desc). */
public final class MenuScreen {

    private MenuScreen() {
    }

    public static Target option(String name) {
        return Target.the("opción de menú '" + name + "'").located(AppiumBy.accessibilityId(name));
    }
}
