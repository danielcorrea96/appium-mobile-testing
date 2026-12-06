package io.github.danielcorrea96.mobile.screens;

import io.appium.java_client.AppiumBy;
import net.serenitybdd.screenplay.targets.Target;

/** Views > Controls > 1. Light Theme. */
public final class ControlsScreen {

    private static final String PKG = "io.appium.android.apis:id/";

    public static final Target TEXT_FIELD =
            Target.the("campo de texto").located(AppiumBy.id(PKG + "edit"));
    public static final Target CHECKBOX_1 =
            Target.the("Checkbox 1").located(AppiumBy.id(PKG + "check1"));
    public static final Target RADIO_BUTTON_2 =
            Target.the("RadioButton 2").located(AppiumBy.id(PKG + "radio2"));
    public static final Target TOGGLE_1 =
            Target.the("primer interruptor").located(AppiumBy.id(PKG + "toggle1"));

    private ControlsScreen() {
    }
}
