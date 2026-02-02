package com.amazon.automation.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import com.amazon.automation.utils.DriverFactory;
import com.amazon.automation.utils.CsvDataReader;

import java.util.List;
import java.util.Map;

public class Hooks {

    // Variable estática para compartir la data con los Steps
    public static List<Map<String, String>> testData;

    // Variable estática para compartir el Scenario con los Steps
    public static Scenario currentScenario;

    @Before
    public void setUp(Scenario scenario) {
        // Guardar el objeto Scenario para usarlo en Steps
        currentScenario = scenario;

        // Inicializar driver
        DriverFactory.initializeDriver(System.getProperty("browser", "chrome"));

        // Obtener el valor de Num_Caso desde los tags
        String numCaso = scenario.getSourceTagNames().stream()
                .filter(tag -> tag.startsWith("@Num_Caso="))
                .map(tag -> tag.replace("@Num_Caso=", ""))
                .findFirst()
                .orElse("ALL"); // por defecto ALL

        // Cargar datos desde CSV
        testData = CsvDataReader.getTestData(numCaso);
    }

    @After
    public void tearDown(Scenario scenario) {
        if (DriverFactory.getDriver() != null) {
            try {
                byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver())
                        .getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Final Screenshot");
            } catch (Exception e) {
                System.out.println("⚠ Error al tomar screenshot en @After: " + e.getMessage());
            } finally {
                DriverFactory.quitDriver();
            }
        }
    }
}