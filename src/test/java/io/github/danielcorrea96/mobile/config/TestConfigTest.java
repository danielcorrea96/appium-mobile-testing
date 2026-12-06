package io.github.danielcorrea96.mobile.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Configuración de ejecución (unitario, sin dispositivo)")
class TestConfigTest {

    @Test
    void executionDefaultsToLocal() {
        assertThat(ExecutionEnvironment.from(null)).isEqualTo(ExecutionEnvironment.LOCAL);
        assertThat(ExecutionEnvironment.from(" BS ")).isEqualTo(ExecutionEnvironment.BROWSERSTACK);
        assertThatThrownBy(() -> ExecutionEnvironment.from("saucelabs"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void systemPropertyWinsOverEnvAndFile() {
        Properties file = new Properties();
        file.setProperty("deviceName", "desde-fichero");
        Properties sys = new Properties();
        sys.setProperty("deviceName", "desde-sistema");

        TestConfig config = new TestConfig(ExecutionEnvironment.LOCAL, file,
                Map.of("DEVICE_NAME", "desde-env"), sys);

        assertThat(config.deviceName()).isEqualTo("desde-sistema");
    }

    @Test
    void envWinsOverFileAndFileOverDefault() {
        Properties file = new Properties();
        file.setProperty("deviceName", "desde-fichero");
        file.setProperty("bs.buildName", "build-fichero");

        TestConfig config = new TestConfig(ExecutionEnvironment.BROWSERSTACK, file,
                Map.of("DEVICE_NAME", "desde-env"), new Properties());

        assertThat(config.deviceName()).isEqualTo("desde-env");
        assertThat(config.bsBuildName()).isEqualTo("build-fichero");
        assertThat(config.platformName()).isEqualTo("Android");
    }

    @Test
    void envKeyConvention() {
        assertThat(TestConfig.toEnvKey("bs.buildName")).isEqualTo("BS_BUILD_NAME");
        assertThat(TestConfig.toEnvKey("hub.url")).isEqualTo("HUB_URL");
    }
}
