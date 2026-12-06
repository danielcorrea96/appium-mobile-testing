plugins {
    java
    alias(libs.plugins.serenity)
    alias(libs.plugins.spotless)
}

group = "io.github.danielcorrea96"
version = "2.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

// Formato mínimo (ver docs/CONVENTIONS.md): ./gradlew spotlessApply lo corrige, spotlessCheck lo verifica en CI.
spotless {
    java {
        target("src/**/*.java")
        importOrder()
        removeUnusedImports()
        trimTrailingWhitespace()
        leadingTabsToSpaces(4)
        endWithNewline()
    }
}

dependencies {
    testImplementation(platform(libs.serenity.bom))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.serenity.core)
    testImplementation(libs.serenity.screenplay)
    testImplementation(libs.serenity.screenplay.webdriver)
    testImplementation(libs.serenity.junit5)
    testImplementation(libs.appium.java.client)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
    testImplementation(libs.archunit.junit5)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(libs.slf4j.simple)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-parameters", "-Xlint:deprecation"))
}

// Propiedades que se pueden pasar por línea de comandos: ./gradlew androidTest -Dexecution=browserstack ...
val forwardedProperties = listOf(
    "execution", "hub.url", "platformName", "automationName", "deviceName", "platformVersion",
    "app", "appPackage", "appActivity", "noReset", "autoGrantPermissions",
    "newCommandTimeout", "implicitWait",
    "browserstack.user", "browserstack.key",
    "bs.projectName", "bs.buildName", "bs.sessionName", "bs.appiumVersion"
)

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    forwardedProperties.forEach { key ->
        System.getProperty(key)?.let { systemProperty(key, it) }
    }
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

// Tests unitarios y de arquitectura: no necesitan dispositivo ni servidor Appium.
tasks.test {
    description = "Ejecuta los tests unitarios y de arquitectura (sin dispositivo)."
    useJUnitPlatform { excludeTags("android") }
}

// Tests end-to-end en Android: necesitan Appium + emulador/dispositivo o BrowserStack.
tasks.register<Test>("androidTest") {
    description = "Ejecuta los tests end-to-end en Android (requiere Appium y un dispositivo)."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform { includeTags("android") }
    outputs.upToDateWhen { false }
    // Borra resultados de Serenity de ejecuciones anteriores para que el informe solo muestre esta.
    doFirst { delete(layout.projectDirectory.dir("target/site/serenity")) }
    finalizedBy(tasks.named("aggregate"))
}

// El informe se regenera siempre (si no, Gradle puede dejar un HTML antiguo marcado como UP-TO-DATE).
tasks.named("aggregate") {
    outputs.upToDateWhen { false }
}
