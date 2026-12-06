package io.github.danielcorrea96.mobile.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Configuración de la ejecución.
 *
 * <p>Prioridad (de mayor a menor):
 * <ol>
 *   <li>Propiedad de sistema: {@code -DdeviceName="Pixel 8"}</li>
 *   <li>Variable de entorno: {@code DEVICE_NAME}, {@code HUB_URL}, {@code BS_BUILD_NAME}...</li>
 *   <li>Fichero {@code src/test/resources/config/<execution>.properties}</li>
 *   <li>Valor por defecto del código</li>
 * </ol>
 */
public final class TestConfig {

    private final ExecutionEnvironment execution;
    private final Properties fileProps;
    private final Map<String, String> env;
    private final Properties sysProps;

    TestConfig(ExecutionEnvironment execution, Properties fileProps,
               Map<String, String> env, Properties sysProps) {
        this.execution = execution;
        this.fileProps = fileProps;
        this.env = env;
        this.sysProps = sysProps;
    }

    public static TestConfig load() {
        Map<String, String> env = System.getenv();
        Properties sys = System.getProperties();
        String raw = lookup("execution", sys, env);
        ExecutionEnvironment execution = ExecutionEnvironment.from(raw);
        return new TestConfig(execution, readProperties(execution), env, sys);
    }

    private static Properties readProperties(ExecutionEnvironment execution) {
        String resource = "/config/" + execution.name().toLowerCase(Locale.ROOT) + ".properties";
        Properties props = new Properties();
        try (InputStream in = TestConfig.class.getResourceAsStream(resource)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + resource, e);
        }
        return props;
    }

    /** {@code bs.buildName} -> {@code BS_BUILD_NAME}; {@code hub.url} -> {@code HUB_URL}. */
    static String toEnvKey(String key) {
        return key.replaceAll("([a-z])([A-Z])", "$1_$2").replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static String lookup(String key, Properties sys, Map<String, String> env) {
        String value = sys.getProperty(key);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        value = env.get(toEnvKey(key));
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return null;
    }

    public String get(String key, String defaultValue) {
        String value = lookup(key, sysProps, env);
        if (value != null) {
            return value;
        }
        value = fileProps.getProperty(key);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return defaultValue;
    }

    public ExecutionEnvironment execution() {
        return execution;
    }

    public String hubUrl() {
        return get("hub.url", "http://127.0.0.1:4723");
    }

    public String platformName() {
        return get("platformName", "Android");
    }

    public String automationName() {
        return get("automationName", "UiAutomator2");
    }

    public String deviceName() {
        return get("deviceName", "Android Emulator");
    }

    public String platformVersion() {
        return get("platformVersion", "");
    }

    /** Ruta local al .apk, o {@code bs://...} / custom_id en BrowserStack. */
    public String app() {
        return get("app", "");
    }

    public String appPackage() {
        return get("appPackage", "");
    }

    public String appActivity() {
        return get("appActivity", "");
    }

    public boolean noReset() {
        return Boolean.parseBoolean(get("noReset", "false"));
    }

    public boolean autoGrantPermissions() {
        return Boolean.parseBoolean(get("autoGrantPermissions", "true"));
    }

    public Duration newCommandTimeout() {
        return Duration.ofSeconds(Long.parseLong(get("newCommandTimeout", "120")));
    }

    public Duration implicitWait() {
        return Duration.ofSeconds(Long.parseLong(get("implicitWait", "5")));
    }

    // --- BrowserStack (bstack:options). Las credenciales solo llegan por -D o variables de entorno. ---

    public String browserStackUser() {
        String value = lookup("browserstack.user", sysProps, env);
        return value != null ? value : env.get("BROWSERSTACK_USERNAME");
    }

    public String browserStackKey() {
        String value = lookup("browserstack.key", sysProps, env);
        return value != null ? value : env.get("BROWSERSTACK_ACCESS_KEY");
    }

    public String bsProjectName() {
        return get("bs.projectName", "appium-mobile-testing");
    }

    public String bsBuildName() {
        return get("bs.buildName", "local-build");
    }

    public String bsSessionName() {
        return get("bs.sessionName", "ApiDemos Android");
    }

    /** Vacío = versión de Appium por defecto de BrowserStack. */
    public String bsAppiumVersion() {
        return get("bs.appiumVersion", "");
    }
}
