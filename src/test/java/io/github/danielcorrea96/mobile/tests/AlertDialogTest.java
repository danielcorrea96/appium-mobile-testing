package io.github.danielcorrea96.mobile.tests;

import static io.github.danielcorrea96.mobile.questions.TheField.isVisible;
import static io.github.danielcorrea96.mobile.questions.TheField.textOf;
import static io.github.danielcorrea96.mobile.screens.AlertDialogsScreen.DIALOG_TITLE;
import static io.github.danielcorrea96.mobile.screens.AlertDialogsScreen.OK_CANCEL_DIALOG_BUTTON;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;

import io.github.danielcorrea96.mobile.tasks.NavigateTo;
import io.github.danielcorrea96.mobile.tasks.RespondToDialog;
import net.serenitybdd.screenplay.actions.Click;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Diálogos de alerta")
class AlertDialogTest extends MobileTest {

    @Test
    @Tag("smoke")
    @DisplayName("Muestra el diálogo OK/Cancel y se cierra al aceptarlo")
    void acceptsOkCancelDialog() {
        // Given: el diálogo OK/Cancel está abierto
        tester.attemptsTo(
                NavigateTo.theMenu("App", "Alert Dialogs"),
                Click.on(OK_CANCEL_DIALOG_BUTTON)
        );
        tester.should(seeThat(textOf(DIALOG_TITLE), startsWith("Lorem ipsum dolor sit aie consectetur")));

        // When: el usuario lo acepta
        tester.attemptsTo(RespondToDialog.accepting());

        // Then: el diálogo se cierra
        tester.should(seeThat(isVisible(DIALOG_TITLE), is(false)));
    }
}
