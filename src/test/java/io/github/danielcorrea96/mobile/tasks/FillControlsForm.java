package io.github.danielcorrea96.mobile.tasks;

import static io.github.danielcorrea96.mobile.screens.ControlsScreen.CHECKBOX_1;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.RADIO_BUTTON_2;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.TEXT_FIELD;
import static io.github.danielcorrea96.mobile.screens.ControlsScreen.TOGGLE_1;

import io.github.danielcorrea96.mobile.interactions.HideKeyboard;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;

/** Rellena el formulario de controles: texto, checkbox, radio y toggle. */
public class FillControlsForm implements Task {

    private final String text;

    public FillControlsForm(String text) {
        this.text = text;
    }

    public static FillControlsForm withText(String text) {
        return Tasks.instrumented(FillControlsForm.class, text);
    }

    @Override
    @Step("{0} rellena el formulario de controles con el texto '#text'")
    public <T extends Actor> void performAs(T actor) {
        actor.attemptsTo(
                Enter.theValue(text).into(TEXT_FIELD),
                HideKeyboard.ifVisible(),
                Click.on(CHECKBOX_1),
                Click.on(RADIO_BUTTON_2),
                Click.on(TOGGLE_1)
        );
    }
}
