package io.github.danielcorrea96.mobile.tests;

import static io.github.danielcorrea96.mobile.questions.TheField.isVisible;
import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;

import io.github.danielcorrea96.mobile.screens.MenuScreen;
import io.github.danielcorrea96.mobile.tasks.NavigateTo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Navegación con scroll")
class NavigationTest extends MobileTest {

    @Test
    @Tag("regression")
    @DisplayName("Hace scroll hasta una opción fuera de pantalla y entra en ella")
    void scrollsToOffscreenOption() {
        // Given / When: el usuario navega a una opción que está fuera de pantalla
        tester.attemptsTo(NavigateTo.theMenu("Views", "Tabs"));

        // Then: entra en la pantalla de esa opción
        tester.should(seeThat(isVisible(MenuScreen.option("1. Content By Id")), is(true)));
    }
}
