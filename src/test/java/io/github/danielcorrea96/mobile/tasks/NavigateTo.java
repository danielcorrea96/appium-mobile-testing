package io.github.danielcorrea96.mobile.tasks;

import io.github.danielcorrea96.mobile.interactions.ScrollTo;
import io.github.danielcorrea96.mobile.screens.MenuScreen;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.actions.Click;

import java.util.List;

/** Navega por los menús de ApiDemos, por ejemplo: Views > Controls > 1. Light Theme. */
public class NavigateTo implements Task {

    private final List<String> path;
    private final String pathDescription;

    public NavigateTo(List<String> path) {
        this.path = List.copyOf(path);
        this.pathDescription = String.join(" > ", path);
    }

    public static NavigateTo theMenu(String... path) {
        return Tasks.instrumented(NavigateTo.class, List.of(path));
    }

    @Override
    @Step("{0} navega a #pathDescription")
    public <T extends Actor> void performAs(T actor) {
        for (String option : path) {
            actor.attemptsTo(
                    ScrollTo.theOption(option),
                    Click.on(MenuScreen.option(option))
            );
        }
    }
}
