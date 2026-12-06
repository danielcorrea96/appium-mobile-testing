package io.github.danielcorrea96.mobile.tests;

import io.github.danielcorrea96.mobile.screens.MenuScreen;
import io.github.danielcorrea96.mobile.tasks.NavigateTo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.danielcorrea96.mobile.questions.TheField.isVisible;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;

@DisplayName("Navegación con scroll")
class NavigationTest extends MobileTest {

    @Test
    @DisplayName("Hace scroll hasta una opción fuera de pantalla y entra en ella")
    void scrollsToOffscreenOption() {
        tester.attemptsTo(NavigateTo.theMenu("Views", "Tabs"));

        tester.should(seeThat(isVisible(MenuScreen.option("1. Content By Id")), is(true)));
    }
}
