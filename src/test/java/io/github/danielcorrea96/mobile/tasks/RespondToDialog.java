package io.github.danielcorrea96.mobile.tasks;

import static io.github.danielcorrea96.mobile.screens.AlertDialogsScreen.DIALOG_CANCEL;
import static io.github.danielcorrea96.mobile.screens.AlertDialogsScreen.DIALOG_OK;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.targets.Target;

/** Acepta o cancela el diálogo abierto. */
public class RespondToDialog implements Task {

    private final boolean accept;
    private final String answer;

    public RespondToDialog(Boolean accept) {
        this.accept = accept;
        this.answer = accept ? "acepta" : "cancela";
    }

    public static RespondToDialog accepting() {
        return Tasks.instrumented(RespondToDialog.class, true);
    }

    public static RespondToDialog cancelling() {
        return Tasks.instrumented(RespondToDialog.class, false);
    }

    @Override
    @Step("{0} #answer el diálogo")
    public <T extends Actor> void performAs(T actor) {
        Target button = accept ? DIALOG_OK : DIALOG_CANCEL;
        actor.attemptsTo(Click.on(button));
    }
}
