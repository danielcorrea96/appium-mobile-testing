# Convenciones — appium-mobile-testing

> **Fuente única de verdad** de las reglas de este proyecto. `CLAUDE.md` solo apunta aquí.
> Cambiar una regla = editar este archivo (y, si está automatizada, su comprobación).

## 1. Lenguaje y estilo
- Java 21 (toolchain de Gradle). Gradle con Kotlin DSL; **todas las versiones en `gradle/libs.versions.toml`**.
- Nombres de código en inglés: paquetes en minúscula, clases `PascalCase`, métodos y variables
  `camelCase`, constantes `UPPER_SNAKE_CASE`. Documentación, comentarios, `@DisplayName` y `@Step` en español.
- Un tipo público por fichero. Clases de utilidades `final` con constructor privado.
- `Locale.ROOT` en todo `toUpperCase` / `toLowerCase`.
- Formato: 4 espacios, UTF-8, LF (`.editorconfig`). Imports ordenados y sin imports sin usar.

### Qué verifica cada herramienta
| Regla | Comprobación |
|---|---|
| Imports ordenados, sin imports sin usar, sin espacios finales | `./gradlew spotlessCheck` (`spotlessApply` lo corrige) |
| Capas solo hacia abajo | `ArchitectureTest.layers_only_depend_downwards` |
| Localizadores (`AppiumBy`, `By`) solo en `screens/` (e `interactions/` para comandos nativos) | `ArchitectureTest.locators_only_in_screens` |
| Prohibido `Thread.sleep` | `ArchitectureTest.no_thread_sleep` |
| Aserciones (AssertJ, Hamcrest, JUnit) solo en tests | `ArchitectureTest.no_assertions_outside_tests` |
| Las Questions no verifican, devuelven valores | `ArchitectureTest.questions_do_not_assert` |
| Sin deprecaciones nuevas | `-Xlint:deprecation` en la compilación |

Todo lo anterior corre con `./gradlew spotlessCheck test` (sin dispositivo) y en el job
"Formato, unitarios y arquitectura" de CI.

## 2. Arquitectura (Screenplay por capas)
```
config  <  screens  <  interactions  <  tasks / questions  <  tests
```
| Paquete | Contiene | No contiene |
|---|---|---|
| `config/` | Creación del driver (local, BrowserStack) y lectura de configuración | Lógica de tests |
| `screens/` | Page objects: `Target` con los localizadores de una pantalla | Acciones ni verificaciones |
| `interactions/` | Acciones de bajo nivel o comandos nativos `mobile:` (scroll, teclado) | Lógica de negocio |
| `tasks/` | Acciones con significado para el usuario (navegar, rellenar formulario) | Aserciones |
| `questions/` | Lo que el actor puede consultar (texto, `checked`, visible) | Aserciones |
| `tests/` | Tests JUnit 5 que extienden `MobileTest` | Localizadores ni llamadas directas al driver |

- Una screen = una pantalla de la app. Para elementos parametrizados, la screen expone un método
  que devuelve un `Target` (`MenuScreen.option("Views")`); el test no construye localizadores.
- Una task = una acción de negocio (máx. ~10 pasos). Factoría estática con nombre legible
  (`NavigateTo.theMenu(...)`, `FillControlsForm.withText(...)`) creada con `Tasks.instrumented`
  para que el paso salga en el informe Serenity con su `@Step`.
- **Reutilizar antes de crear:** buscar en `screens/`, `tasks/` y `questions/` antes de añadir una clase.

## 3. Localizadores
- Orden de preferencia: `AppiumBy.accessibilityId` > `AppiumBy.id` (resource-id) > `-android uiautomator`
  sin `UiScrollable` (obsoleto) > XPath corto, solo si no hay otra opción y justificado en un comentario.
- Prohibido: XPath con índices o rutas absolutas, coordenadas fijas.
- Scroll con `ScrollTo` (`mobile: scroll`), no con `UiScrollable`.

## 4. Tests
- Un concepto por test; tests independientes: cada test abre su propia sesión de Appium (`noReset=false`).
- Etiquetas obligatorias: `android` (heredada de `MobileTest`) y nivel `smoke` o `regression`.
  `./gradlew test` excluye `android`; `./gradlew androidTest` solo ejecuta `android`.
- Estructura Given / When / Then con comentarios.
- Verificar con `tester.should(seeThat(question, matcher))`.
- **Prohibido `Thread.sleep`**: usar las esperas de Serenity/Appium.
- Sin URLs ni capacidades en los tests: todo sale de `TestConfig`.

## 5. Configuración y secretos
- Prioridad: `-Dpropiedad` > variable de entorno > `src/test/resources/config/<execution>.properties` > valor por defecto.
- Credenciales de BrowserStack solo por `BROWSERSTACK_USERNAME` / `BROWSERSTACK_ACCESS_KEY`
  (secretos de GitHub en CI, `.env` en local). Nunca subir `.env` ni rutas locales.
- El APK no se versiona: `scripts/download-app.sh` lo descarga con checksum fijo.

## 6. Git y CI
- Commits con Conventional Commits (`feat:`, `fix:`, `ci:`, `docs:`, `chore:`), en español.
- Ramas cortas y PR a `master`; CI en verde (formato, unitarios, arquitectura, emulador) antes del merge.
- Las versiones de Appium y del driver UiAutomator2 de CI están fijadas en `.github/workflows/ci.yml`.
