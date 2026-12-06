# appium-mobile-testing

[![CI](https://github.com/danielcorrea96/appium-mobile-testing/actions/workflows/ci.yml/badge.svg)](https://github.com/danielcorrea96/appium-mobile-testing/actions/workflows/ci.yml)
[![BrowserStack](https://github.com/danielcorrea96/appium-mobile-testing/actions/workflows/browserstack.yml/badge.svg)](https://github.com/danielcorrea96/appium-mobile-testing/actions/workflows/browserstack.yml)

Automatización de pruebas móviles **Android** con **Appium 4**, **Java 21** y **Serenity BDD Screenplay**.
Los tests se ejecutan en un emulador dentro de GitHub Actions y, opcionalmente, en dispositivos reales de **BrowserStack**.

La app bajo prueba es [ApiDemos](https://github.com/appium/android-apidemos) (la app de ejemplo oficial de Appium, licencia Apache-2.0). No se versiona en el repositorio: se descarga con un script.

## Qué demuestra

- Screenplay con capas separadas: **screens** (los page objects: solo localizadores), **tasks**, **interactions** y **questions**.
- Localizadores estables por `accessibility id` e `id` de recurso, sin XPath.
- Gestos nativos con comandos `mobile:` del driver UiAutomator2 (scroll hasta un elemento).
- Formularios nativos (texto, checkbox, radio, toggle), diálogos de alerta y navegación con scroll.
- Configuración por capas (`-D` > variables de entorno > `.properties`) y el mismo test en local o en la nube.
- CI con emulador Android, informe de Serenity y log de Appium como artefactos.
- Tests unitarios de la configuración y tests de arquitectura (ArchUnit) que corren sin dispositivo.
- Convenciones documentadas en [docs/CONVENTIONS.md](docs/CONVENTIONS.md) y comprobadas en CI (Spotless + ArchUnit).

## Stack

| Componente | Versión |
|---|---|
| Java | 21 (toolchain de Gradle) |
| Gradle | 9.9 (Kotlin DSL + version catalog) |
| Appium server | 4.0 |
| Driver UiAutomator2 | 10.5 |
| Appium java-client | 11.1 |
| Serenity BDD (Screenplay + JUnit 5) | 5.4 |
| JUnit | 6.1 |

## Estructura

```
src/test/java/io/github/danielcorrea96/mobile/
├── config/        # Creación del driver: local o BrowserStack, y lectura de configuración
├── screens/       # Page objects: localizadores de cada pantalla (Target)
├── interactions/  # Acciones de bajo nivel: ocultar teclado, scroll nativo
├── tasks/         # Acciones de negocio: navegar por menús, rellenar formularios, responder diálogos
├── questions/     # Lo que el actor consulta para verificar: texto, checked, visible
└── tests/         # Tests JUnit 5 (etiqueta "android")
src/test/resources/
├── config/local.properties         # Emulador + Appium en localhost
├── config/browserstack.properties  # BrowserStack App Automate
└── serenity.conf
scripts/
├── download-app.sh         # Descarga ApiDemos-debug.apk en apps/
├── run-android-tests.sh    # Arranca Appium y lanza los tests (CI y local)
└── upload-browserstack.sh  # Sube el APK a BrowserStack con custom_id=ApiDemos
```

Un test se lee como el comportamiento del usuario:

```java
tester.attemptsTo(
        NavigateTo.theMenu("Views", "Controls", "1. Light Theme"),
        FillControlsForm.withText("Hola Appium")
);
tester.should(
        seeThat(textOf(TEXT_FIELD), equalTo("Hola Appium")),
        seeThat(isChecked(CHECKBOX_1), is(true))
);
```

## Requisitos para ejecutar en local

- JDK 21
- Node.js 22 o 24
- Android SDK con un emulador creado (o un móvil con depuración USB) visible en `adb devices`
- Appium 4 y el driver UiAutomator2:

```bash
npm install -g appium@4
appium driver install uiautomator2
```

## Cómo ejecutar

**Formato, tests unitarios y de arquitectura** (no necesitan dispositivo):

```bash
./gradlew spotlessCheck test   # ./gradlew spotlessApply corrige el formato
```

**Tests end-to-end en un emulador o dispositivo local:**

```bash
# 1. Arranca tu emulador (Android Studio > Device Manager, o `emulator -avd <nombre>`)
# 2. Todo en uno: descarga el APK, arranca Appium y ejecuta los tests
./scripts/run-android-tests.sh

# O paso a paso, con Appium ya arrancado en otra terminal (`appium`):
./scripts/download-app.sh
./gradlew androidTest
```

**Tests en BrowserStack:**

```bash
cp .env.example .env    # rellena tu usuario y access key
set -a; source .env; set +a
./scripts/upload-browserstack.sh
./gradlew androidTest -Dexecution=browserstack -DdeviceName="Samsung Galaxy S24" -DplatformVersion=14.0
```

**Ejecutar un solo test:**

```bash
./gradlew androidTest --tests "*AlertDialogTest"
```

## Configuración

Cada valor se busca en este orden: propiedad `-D` → variable de entorno → `src/test/resources/config/<execution>.properties` → valor por defecto.

| Propiedad | Variable de entorno | Ejemplo |
|---|---|---|
| `execution` | `EXECUTION` | `local` (por defecto) o `browserstack` |
| `hub.url` | `HUB_URL` | `http://127.0.0.1:4723` |
| `deviceName` | `DEVICE_NAME` | `Google Pixel 8` |
| `platformVersion` | `PLATFORM_VERSION` | `14.0` |
| `app` | `APP` | `apps/ApiDemos-debug.apk`, `bs://<hash>` o `ApiDemos` |
| `bs.buildName` | `BS_BUILD_NAME` | `gh-42` |

Las credenciales de BrowserStack solo se leen de `BROWSERSTACK_USERNAME` y `BROWSERSTACK_ACCESS_KEY`. No van en ningún fichero del repositorio.

## Informes

Al terminar `androidTest` se genera el informe de Serenity en `target/site/serenity/index.html`, con cada paso del actor y capturas de pantalla.
En GitHub Actions se publica como artefacto (`serenity-report-api-34`), junto con los resultados JUnit y el log de Appium.

## Integración continua

| Workflow | Cuándo | Qué hace |
|---|---|---|
| `ci.yml` | push a `master`, PR, manual | Comprueba formato, tests unitarios y de arquitectura; después levanta un emulador Android API 34, arranca Appium 4 y ejecuta los E2E |
| `browserstack.yml` | push a `master`, PR, manual (con dispositivo y versión a elegir) | Sube el APK y ejecuta los E2E en un dispositivo real. Se omite si el repositorio no tiene los secretos `BROWSERSTACK_USERNAME` y `BROWSERSTACK_ACCESS_KEY` |

## Añadir un test nuevo

Las reglas completas están en [docs/CONVENTIONS.md](docs/CONVENTIONS.md).

1. Localizadores de la pantalla en `screens/` (preferir `AppiumBy.accessibilityId` o `AppiumBy.id`).
2. Acciones del usuario como `Task` en `tasks/`; si necesitas un gesto o comando nativo, una `Interaction` en `interactions/`.
3. Verificaciones como `Question` en `questions/`.
4. Una clase en `tests/` que extienda `MobileTest`, con etiqueta `smoke` o `regression` y estructura Given / When / Then.
