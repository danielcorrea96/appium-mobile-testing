package io.github.danielcorrea96.mobile.config;

import java.util.Locale;

/**
 * Destinos de ejecución soportados. Se elige con {@code -Dexecution=local|browserstack}
 * o con la variable de entorno {@code EXECUTION}.
 *
 * <p>Para añadir otro proveedor cloud: 1) nuevo valor aquí, 2) nueva implementación de
 * {@link DriverProvider}, 3) registrarla en {@link DriverFactory}.
 */
public enum ExecutionEnvironment {
    LOCAL,
    BROWSERSTACK;

    public static ExecutionEnvironment from(String value) {
        if (value == null || value.isBlank()) {
            return LOCAL;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "local" -> LOCAL;
            case "browserstack", "bs" -> BROWSERSTACK;
            default -> throw new IllegalArgumentException(
                    "execution desconocido: '" + value + "'. Valores válidos: local, browserstack");
        };
    }
}
