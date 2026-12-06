package io.github.danielcorrea96.mobile.tests;

import static io.github.danielcorrea96.mobile.questions.TheField.isChecked;
import static io.github.danielcorrea96.mobile.questions.TheField.textOf;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.CHECKBOX_1;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.RADIO_BUTTON_2;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.TEXT_FIELD;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.TOGGLE_1;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import io.github.danielcorrea96.mobile.tasks.FillControlsForm;
import io.github.danielcorrea96.mobile.tasks.NavigateTo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Formulario de controles nativos")
class ControlsTest extends MobileTest {

    private static final String TEXT = "Hola Appium";

    @Test
    @Tag("smoke")
    @DisplayName("Rellena texto, checkbox, radio y toggle y conserva los valores")
    void fillsNativeControls() {
        // Given: el usuario está en la pantalla de controles
        tester.attemptsTo(NavigateTo.theMenu("Views", "Controls", "1. Light Theme"));

        // When: rellena el formulario
        tester.attemptsTo(FillControlsForm.withText(TEXT));

        // Then: cada control conserva su valor
        tester.should(
                seeThat(textOf(TEXT_FIELD), equalTo(TEXT)),
                seeThat(isChecked(CHECKBOX_1), is(true)),
                seeThat(isChecked(RADIO_BUTTON_2), is(true)),
                seeThat(isChecked(TOGGLE_1), is(true))
        );
    }
}
