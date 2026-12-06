package io.github.danielcorrea96.mobile.config;

import io.appium.java_client.android.AndroidDriver;

/** Contrato de cada destino de ejecución. */
public interface DriverProvider {
    AndroidDriver create(TestConfig config);
}
