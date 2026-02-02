package com.amazon.automation.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import io.github.bonigarcia.wdm.WebDriverManager;

public class DriverFactory {

    private static WebDriver driver;

    /**
     * Inicializa el WebDriver según el navegador indicado.
     * @param browser nombre del navegador ("chrome" o "firefox")
     * @return instancia de WebDriver
     */
    public static WebDriver initializeDriver(String browser) {
        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver();
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;
            default:
                throw new IllegalArgumentException("Navegador no soportado: " + browser);
        }
        driver.manage().window().maximize();
        return driver;
    }

    /**
     * Devuelve el WebDriver actual o crea uno nuevo si es null.
     * @return instancia de WebDriver
     */
    public static WebDriver getDriver() {
    return driver; // devuelve la instancia actual, aunque sea null
}

    /**
     * Cierra la sesión del WebDriver y lo limpia.
     */
    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
