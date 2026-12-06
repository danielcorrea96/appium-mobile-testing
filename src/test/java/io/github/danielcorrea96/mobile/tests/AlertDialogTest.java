package io.github.danielcorrea96.mobile.tests;

import io.github.danielcorrea96.mobile.tasks.NavigateTo;
import io.github.danielcorrea96.mobile.tasks.RespondToDialog;
import net.serenitybdd.screenplay.actions.Click;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.danielcorrea96.mobile.questions.TheField.isVisible;
import static io.github.danielcorrea96.mobile.questions.TheField.textOf;
import static io.github.danielcorrea96.mobile.screens.AlertDialogsScreen.DIALOG_TITLE;
import static io.github.danielcorrea96.mobile.screens.AlertDialogsScreen.OK_CANCEL_DIALOG_BUTTON;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

@DisplayName("Diálogos de alerta")
class AlertDialogTest extends MobileTest {

    @Test
    @DisplayName("Muestra el diálogo OK/Cancel y se cierra al aceptarlo")
    void acceptsOkCancelDialog() {
        tester.attemptsTo(
                NavigateTo.theMenu("App", "Alert Dialogs"),
                Click.on(OK_CANCEL_DIALOG_BUTTON)
        );
        tester.should(seeThat(textOf(DIALOG_TITLE), startsWith("Lorem ipsum dolor sit aie consectetur")));

        tester.attemptsTo(RespondToDialog.accepting());

        tester.should(seeThat(isVisible(DIALOG_TITLE), is(false)));
    }
}
