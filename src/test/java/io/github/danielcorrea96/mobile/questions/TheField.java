package io.github.danielcorrea96.mobile.questions;

import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;
import net.serenitybdd.screenplay.targets.Target;

/** Preguntas sobre el estado de un control de la pantalla. */
public final class TheField {

    private TheField() {
    }

    /** Texto mostrado por el elemento. */
    public static Question<String> textOf(Target target) {
        return Question.about("el texto de " + target.getName())
                .answeredBy(actor -> Text.of(target).answeredBy(actor).trim());
    }

    /** Atributo {@code checked} de Android (checkbox, radio, toggle). */
    public static Question<Boolean> isChecked(Target target) {
        return Question.about("si " + target.getName() + " está marcado")
                .answeredBy(actor -> Boolean.parseBoolean(
                        target.resolveFor(actor).getElement().getAttribute("checked")));
    }

    /** Si hay algún elemento visible que coincida con el target. */
    public static Question<Boolean> isVisible(Target target) {
        return Question.about("si " + target.getName() + " es visible")
                .answeredBy(actor -> !target.resolveAllFor(actor).isEmpty()
                        && target.resolveFor(actor).isDisplayed());
    }
}
