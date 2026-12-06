package io.github.danielcorrea96.mobile.screens;

import io.appium.java_client.AppiumBy;
import net.serenitybdd.screenplay.targets.Target;

/** App > Alert Dialogs. */
public final class AlertDialogsScreen {

    public static final Target OK_CANCEL_DIALOG_BUTTON = Target.the("botón 'OK Cancel dialog with a message'")
            .located(AppiumBy.id("io.appium.android.apis:id/two_buttons"));
    public static final Target DIALOG_TITLE =
            Target.the("título del diálogo").located(AppiumBy.id("android:id/alertTitle"));
    public static final Target DIALOG_OK =
            Target.the("botón OK del diálogo").located(AppiumBy.id("android:id/button1"));
    public static final Target DIALOG_CANCEL =
            Target.the("botón Cancel del diálogo").located(AppiumBy.id("android:id/button2"));

    private AlertDialogsScreen() {
    }
}
