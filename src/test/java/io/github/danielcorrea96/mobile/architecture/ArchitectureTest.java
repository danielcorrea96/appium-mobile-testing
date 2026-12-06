package io.github.danielcorrea96.mobile.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * Reglas de docs/CONVENTIONS.md comprobadas en cada {@code ./gradlew test}.
 * Si una regla cambia, se cambia aquí y en CONVENTIONS.md a la vez.
 */
@AnalyzeClasses(packages = "io.github.danielcorrea96.mobile", importOptions = ImportOption.OnlyIncludeTests.class)
class ArchitectureTest {

    private static final String BASE = "io.github.danielcorrea96.mobile";

    @ArchTest
    static final ArchRule layers_only_depend_downwards = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Config").definedBy(BASE + ".config..")
            .layer("Screens").definedBy(BASE + ".screens..")
            .layer("Interactions").definedBy(BASE + ".interactions..")
            .layer("Tasks").definedBy(BASE + ".tasks..")
            .layer("Questions").definedBy(BASE + ".questions..")
            .layer("Tests").definedBy(BASE + ".tests..")
            .whereLayer("Tests").mayNotBeAccessedByAnyLayer()
            .whereLayer("Tasks").mayOnlyBeAccessedByLayers("Tests")
            .whereLayer("Questions").mayOnlyBeAccessedByLayers("Tests")
            .whereLayer("Interactions").mayOnlyBeAccessedByLayers("Tasks", "Tests")
            .whereLayer("Screens").mayOnlyBeAccessedByLayers("Tasks", "Questions", "Tests")
            .whereLayer("Config").mayOnlyBeAccessedByLayers("Tests", "Interactions")
            .ignoreDependency(com.tngtech.archunit.base.DescribedPredicate.alwaysTrue(),
                    com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage(BASE + ".architecture.."));

    @ArchTest
    static final ArchRule locators_only_in_screens = noClasses()
            .that().resideOutsideOfPackages(BASE + ".screens..", BASE + ".interactions..", BASE + ".architecture..")
            .should().dependOnClassesThat().belongToAnyOf(AppiumBy.class, By.class)
            .because("los localizadores se definen solo en screens/ (page objects)");

    @ArchTest
    static final ArchRule no_thread_sleep = noClasses()
            .should().callMethod(Thread.class, "sleep", long.class)
            .because("se espera con las esperas de Serenity/Appium, nunca con pausas fijas");

    @ArchTest
    static final ArchRule no_assertions_outside_tests = noClasses()
            .that().resideOutsideOfPackages(BASE + ".tests..", BASE + ".config..", BASE + ".architecture..")
            .should().dependOnClassesThat().resideInAnyPackage("org.assertj..", "org.hamcrest..", "org.junit..")
            .because("las verificaciones de negocio van solo en los tests");

    @ArchTest
    static final ArchRule questions_do_not_assert = noClasses()
            .that().resideInAPackage(BASE + ".questions..")
            .should().dependOnClassesThat().resideInAPackage("net.serenitybdd.screenplay.ensure..")
            .because("una Question devuelve un valor; el test decide si es correcto");
}
