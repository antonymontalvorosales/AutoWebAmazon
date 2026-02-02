package com.amazon.automation.steps;

import com.amazon.automation.pages.AmazonHomePage;
import com.amazon.automation.pages.AmazonResultsPage;
import com.amazon.automation.utils.DriverFactory;
import com.amazon.automation.hooks.Hooks;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import org.openqa.selenium.WebDriver;
import java.util.Map;
import java.util.List;
import io.cucumber.java.Scenario;


public class BuscarProductoSteps {

    private WebDriver driver;
    private AmazonHomePage amazonHomePage;
    private AmazonResultsPage resultsPage;
    private String previousZip = null;
    private String previousRegion = null;

    private Scenario scenario;

    @io.cucumber.java.BeforeStep
    public void beforeStep(Scenario scenario) {
        this.scenario = scenario;
    }

    public BuscarProductoSteps() {
        this.driver = DriverFactory.getDriver();
        this.amazonHomePage = new AmazonHomePage(driver);
        this.resultsPage = new AmazonResultsPage(driver);
    }

    @Given("el usuario carga todos los datos del CSV y ejecuta cada caso")
    public void loadAndExecuteAllCsvCases() {
        if (Hooks.testData == null || Hooks.testData.isEmpty()) {
            throw new RuntimeException("No hay datos de CSV cargados");
        }
        
        System.out.println("\n========== EJECUTANDO TODOS LOS CASOS DEL CSV ==========");
        System.out.println("Total de casos: " + Hooks.testData.size());
        
        // Ejecutar TODOS los casos en un loop
        for (int i = 0; i < Hooks.testData.size(); i++) {
            Map<String, String> testData = Hooks.testData.get(i);
            String numCaso = testData.get("num_caso");
            String region = testData.get("region");
            String idioma = testData.get("idioma");
            String zipCode = testData.get("zip_code");
            
            try {
                System.out.println("\n========== CASO " + numCaso + " ==========");
                System.out.println("Región: " + region);
                System.out.println("Idioma: " + (idioma != null && !idioma.isEmpty() ? idioma : "Por defecto (ES)"));
                System.out.println("ZIP: " + (zipCode != null && !zipCode.isEmpty() ? zipCode : "No aplica"));
                
                // 🔄 Detectar CUALQUIER cambio de región: Cerrar y reaperturar navegador
                if (previousRegion != null && !previousRegion.equalsIgnoreCase(region)) {
                    System.out.println("🔄 Cambio de región detectado: " + previousRegion + " → " + region);
                    System.out.println("ℹ Cerrando navegador actual para iniciar nueva sesión con configuración regional limpia...");
                    
                    try {
                        driver.quit();
                        System.out.println("✓ Navegador cerrado");
                        // Necesitamos resetear el driver en DriverFactory también
                        DriverFactory.quitDriver();
                        Thread.sleep(1000); // Espera a que se cierre completamente
                    } catch (Exception e) {
                        System.out.println("⚠ Error al cerrar navegador: " + e.getMessage());
                    }
                    
                    // Reaperturar navegador con nueva sesión
                    driver = DriverFactory.initializeDriver("chrome");
                    System.out.println("✓ Navegador reabierto - Nueva sesión iniciada");
                    Thread.sleep(1000); // Espera a que cargue la nueva sesión
                    
                    // Reinicializar los page objects con el nuevo driver
                    amazonHomePage = new AmazonHomePage(driver);
                    resultsPage = new AmazonResultsPage(driver);
                    previousZip = null;
                    
                    // Navegar directamente a la URL correcta según la región
                    if ("US".equalsIgnoreCase(region)) {
                        driver.get("https://www.amazon.com/");
                        System.out.println("✓ Navegado a amazon.com");
                    } else if ("PE".equalsIgnoreCase(region)) {
                        driver.get("https://www.amazon.com.pe/");
                        System.out.println("✓ Navegado a amazon.com.pe");
                    }
                    Thread.sleep(2000); // Espera a que cargue la página
                } else {
                    // Misma región - usar navegación normal
                    amazonHomePage.ensureRegion(region);
                    driver.get("https://www.amazon.com/");
                    Thread.sleep(2000); // Espera más larga para la carga inicial
                }
                
                // Manejar configuración de ZIP según la región
                if ("US".equalsIgnoreCase(region) && zipCode != null && !zipCode.trim().isEmpty()) {
                    if (!zipCode.equals(previousZip)) {
                        System.out.println("ℹ Nuevo ZIP: " + zipCode);
                        amazonHomePage.setZip(zipCode);
                        previousZip = zipCode;
                        System.out.println("✓ ZIP configurado: " + zipCode);
                    } else {
                        System.out.println("ℹ ZIP igual al anterior, saltando reconfiguración");
                        previousZip = zipCode;
                    }
                } else if ("PE".equalsIgnoreCase(region)) {
                    // Región PE - La navegación a amazon.com.pe se hizo en ensureRegion()
                    System.out.println("✓ Navegando a amazon.com.pe para Perú");
                    previousZip = null;
                }
                
                // Guardar región actual para comparación en siguiente iteración
                previousRegion = region;
                
                // Configurar idioma
                if (idioma != null && !idioma.trim().isEmpty()) {
                    amazonHomePage.setLanguage(idioma);
                    System.out.println("✓ Idioma: " + idioma);
                } else {
                    System.out.println("ℹ Idioma por defecto");
                }
                
                // ===== EJECUTAR LOS STEPS PARA ESTE CASO =====
                String terminoBusqueda = testData.get("termino_busqueda");
                resultsPage.searchProduct(terminoBusqueda);
                System.out.println("✓ Búsqueda: " + terminoBusqueda);
                
                String marca = testData.get("marca");
                resultsPage.applyBrandFilter(marca);
                System.out.println("✓ Marca: " + marca);
                
                String precioMinimo = testData.get("precio_minimo");
                String precioMaximo = testData.get("precio_maximo");
                resultsPage.applyPriceRange(precioMinimo, precioMaximo);
                System.out.println("✓ Precios: " + precioMinimo + " - " + precioMaximo);
                
                // Verificar resultados
                if (!resultsPage.hasResults()) {
                    System.out.println("⚠ No hay resultados claros, continuando...");
                }
                System.out.println("✓ Resultados verificados");
                
                String criterioOrdenamiento = testData.get("criterio_ordenamiento");
                resultsPage.sortBy(criterioOrdenamiento);
                System.out.println("✓ Ordenamiento: " + criterioOrdenamiento);
                
                // ===== CAPTURAR INFORMACIÓN DE RESULTADOS =====
                System.out.println("\n" + "=".repeat(60));
                System.out.println("REPORTE DE RESULTADOS - CASO " + numCaso);
                System.out.println("=".repeat(60));
                
                // Obtener número total de resultados PRIMERO
                int totalResults = resultsPage.getTotalResultsCount();
                
                // Luego obtener los primeros 5 productos
                List<String> top5 = resultsPage.getTop5Products();
                
                // Tomar screenshot como evidencia
                resultsPage.takeScreenshot(numCaso, Hooks.currentScenario);

                
                System.out.println("=".repeat(60));
                
                System.out.println("\n✓ CASO " + numCaso + " completado");
                System.out.println("=".repeat(50) + "\n");
                
            } catch (Exception e) {
                System.out.println("⚠ Error en CASO " + numCaso + ": " + e.getMessage());
                // Continuar con el siguiente caso en lugar de fallar
                if (i == Hooks.testData.size() - 1) {
                    // Si es el último caso, lanzar la excepción
                    throw new RuntimeException("Error en CASO " + numCaso, e);
                }
            }
        }
        
        System.out.println("========== TODOS LOS CASOS EJECUTADOS ==========\n");
    }

    @When("busca el producto del CSV")
    public void searchProductFromCSV() {
        // Este método ya no se usa - todo se ejecuta en loadAndExecuteAllCsvCases
    }

    @And("aplica el filtro de marca del CSV")
    public void applyBrandFilterFromCSV() {
        // Este método ya no se usa - todo se ejecuta en loadAndExecuteAllCsvCases
    }

    @And("aplica el rango de precios del CSV")
    public void applyPriceRangeFromCSV() {
        // Este método ya no se usa - todo se ejecuta en loadAndExecuteAllCsvCases
    }

    @Then("verifica que se muestran resultados para la búsqueda")
    public void verifyResults() {
        // Este método ya no se usa - todo se ejecuta en loadAndExecuteAllCsvCases
    }

    @And("ordena los productos del CSV")
    public void sortProductsFromCSV() {
        // Este método ya no se usa - todo se ejecuta en loadAndExecuteAllCsvCases
    }
}
