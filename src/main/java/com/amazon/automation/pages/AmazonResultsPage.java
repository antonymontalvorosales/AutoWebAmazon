package com.amazon.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.TimeoutException;

import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import io.cucumber.java.Scenario;

public class AmazonResultsPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // Localizadores
    private By searchBox = By.id("twotabsearchtextbox");
    private By resultsContainer = By.cssSelector("span[data-component-type='s-search-results']");
    private By minPrice = By.id("low-price");
    private By maxPrice = By.id("high-price");
    private By applyPriceButton = By.xpath("//input[@aria-labelledby='a-autoid-1-announce']");
    private By sortDropdown = By.id("s-result-sort-select");

    public AmazonResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
        new File("target/screenshots").mkdirs();
    }

    /** Buscar producto en la barra de búsqueda */
public void searchProduct(String terminoBusqueda) {
    try {
        Thread.sleep(3000); // buffer inicial

        handleContinueShoppingIfPresent();
        handleRegionConfirmationIfPresent();

        // 🔎 Fix: limpiar estado inert/aria-hidden y overlays globales
        ((JavascriptExecutor) driver).executeScript(
            "var page=document.getElementById('a-page');" +
            "if(page){ page.removeAttribute('aria-hidden'); page.removeAttribute('inert'); }" +
            "var overlays=document.querySelectorAll('.a-modal-overlay, .s-off-screen, [role=\"dialog\"]');" +
            "overlays.forEach(o=>o.style.display='none');"
        );

        limpiarModales();

        int reintentos = 3;
        boolean exitoso = false;

        for (int i = 0; i < reintentos && !exitoso; i++) {
            try {
                WebElement box = new WebDriverWait(driver, Duration.ofSeconds(20))
                        .until(ExpectedConditions.elementToBeClickable(searchBox));

                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", box);
                Thread.sleep(500);

                box.clear();
                box.sendKeys(terminoBusqueda);
                Thread.sleep(300);
                box.sendKeys(Keys.RETURN);

                exitoso = true;
                System.out.println("✓ Búsqueda ejecutada correctamente");

            } catch (ElementNotInteractableException e) {
                System.out.println("⚠ Error en intento " + (i+1) + ": " + e.getMessage());
                if (i < reintentos - 1) {
                    limpiarModales();
                    Thread.sleep(1000);
                } else {
                    WebElement box = driver.findElement(searchBox);
                    ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].removeAttribute('disabled'); arguments[0].removeAttribute('readonly');" +
                        "arguments[0].value='" + terminoBusqueda + "';" +
                        "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                        "arguments[0].dispatchEvent(new KeyboardEvent('keydown', {key:'Enter', bubbles:true}));",
                        box
                    );
                    exitoso = true;
                    System.out.println("✓ Búsqueda ejecutada con JavaScript (fallback)");
                }
            }
        }

        // Validación final más tolerante
        new WebDriverWait(driver, Duration.ofSeconds(25))
            .until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".s-main-slot")),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("div.s-result-list")),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("span[data-component-type='s-search-results']")),
                ExpectedConditions.presenceOfElementLocated(By.xpath("//span[contains(text(),'No se encontraron resultados')]"))
            ));

    } catch (Exception e) {
        // Debug automático en caso de error
        try {
            String currentUrl = driver.getCurrentUrl();
            String title = driver.getTitle();
            String bodyHtml = driver.findElement(By.tagName("body")).getAttribute("innerHTML");

            System.out.println("===== DEBUG PAGE STATE =====");
            System.out.println("URL actual: " + currentUrl);
            System.out.println("Título: " + title);
            System.out.println("Body HTML (primeros 2000 chars):\n" +
                               bodyHtml.substring(0, Math.min(bodyHtml.length(), 2000)) + "...\n");
            System.out.println("============================");
        } catch (Exception ex) {
            System.out.println("⚠ No se pudo obtener estado de la página: " + ex.getMessage());
        }

        throw new RuntimeException("Error en searchProduct: " + e.getMessage(), e);
    }
}

    /** Manejo de pantalla 'Continue shopping' */
    private void handleContinueShoppingIfPresent() {
        try {
            WebElement continueBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[contains(text(),'Continue shopping')]")));
            if (continueBtn.isDisplayed()) {
                continueBtn.click();
                new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.invisibilityOf(continueBtn));
            }
        } catch (TimeoutException e) {
            // No apareció
        }
    }

    /** Manejo de confirmación de región/ZIP */
    private void handleRegionConfirmationIfPresent() {
        try {
            WebElement continuarBtn = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//input[@type='submit' and @value='Continuar']")));
            if (continuarBtn.isDisplayed()) {
                continuarBtn.click();
                new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.invisibilityOf(continuarBtn));
            }
        } catch (TimeoutException e) {
            // No apareció
        }
    }

        /** Limpiar modales y overlays */
    private void limpiarModales() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                "var modals = document.querySelectorAll('[role=\"dialog\"], .a-modal-scroller, div[data-feature-id]'); " +
                "modals.forEach(function(m) { m.style.display = 'none'; m.style.visibility = 'hidden'; });" +
                "var overlays = document.querySelectorAll('.a-modal-overlay, div.s-off-screen'); " +
                "overlays.forEach(function(o) { o.style.display = 'none'; o.style.visibility = 'hidden'; });" +
                "document.body.style.overflow = 'auto';"
            );
        } catch (Exception e) {
            // Ignorar si falla la limpieza
        }
    }

    /** Verificar que hay resultados */
    public boolean hasResults() {
        return driver.findElements(resultsContainer).size() > 0;
    }

    /** Obtener el número total de resultados encontrados */
    public int getTotalResultsCount() {
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("div.s-result-item")));

            // Estrategia 1: infoElements
            try {
                List<WebElement> infoElements = driver.findElements(By.cssSelector("div.s-result-info span"));
                for (WebElement element : infoElements) {
                    String text = element.getText();
                    if (text.contains("de") && text.contains("-")) {
                        String countStr = text.substring(text.lastIndexOf("de") + 2).trim().replaceAll("[^0-9]", "");
                        if (!countStr.isEmpty()) return Integer.parseInt(countStr);
                    }
                }
            } catch (Exception ignored) {}

            // Estrategia 2: aria-label
            try {
                List<WebElement> elements = driver.findElements(By.cssSelector("span[aria-label*='resultados']"));
                if (!elements.isEmpty()) {
                    String ariaLabel = elements.get(0).getAttribute("aria-label");
                    if (ariaLabel != null) {
                        String countStr = ariaLabel.replaceAll("[^0-9]", "");
                        if (!countStr.isEmpty()) return Integer.parseInt(countStr);
                    }
                }
            } catch (Exception ignored) {}

            // Fallback: contar items visibles
            List<WebElement> allItems = driver.findElements(By.cssSelector("div.s-result-item"));
            return allItems.size();

        } catch (Exception e) {
            System.out.println("[WARN] No se pudo obtener el total de resultados");
            return 0;
        }
    }

        /** Obtener los primeros 5 productos con sus precios */
    public List<String> getTop5Products() {
        List<String> products = new ArrayList<>();
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("div.s-result-item")));
            List<WebElement> productItems = driver.findElements(By.cssSelector("div.s-result-item"));

            int productCount = 0;
            for (int i = 0; i < productItems.size() && productCount < 5; i++) {
                try {
                    WebElement item = productItems.get(i);
                    String productName = "";
                    String price = "";

                    // Nombre del producto
                    try {
                        String brand = "";
                        List<WebElement> allH2 = item.findElements(By.cssSelector("h2"));
                        if (!allH2.isEmpty()) brand = allH2.get(0).getText().trim();

                        String fullName = "";
                        try {
                            WebElement productLink = item.findElement(By.cssSelector("h2 a[aria-label]"));
                            fullName = productLink.getAttribute("aria-label");
                            if (fullName == null || fullName.isEmpty()) {
                                List<WebElement> nameSpans = item.findElements(By.cssSelector("h2 a span"));
                                if (!nameSpans.isEmpty()) fullName = nameSpans.get(0).getText().trim();
                            }
                        } catch (Exception e) {
                            if (allH2.size() > 1) fullName = allH2.get(1).getText().trim();
                        }

                        if (!brand.isEmpty() && !fullName.isEmpty()) {
                            productName = brand + " - " + fullName;
                        } else if (!fullName.isEmpty()) {
                            productName = fullName;
                        } else if (!brand.isEmpty()) {
                            productName = brand;
                        }
                    } catch (Exception e) {
                        continue;
                    }

                    // Precio del producto
                    try {
                        // Estrategia 1: span con precio entero y fracción
                        List<WebElement> priceWhole = item.findElements(By.cssSelector("span.a-price-whole"));
                        if (!priceWhole.isEmpty()) {
                            String wholePart = priceWhole.get(0).getText().trim();
                            List<WebElement> priceFraction = item.findElements(By.cssSelector("span.a-price-fraction"));
                            if (!priceFraction.isEmpty()) {
                                String decimalPart = priceFraction.get(0).getText().trim();
                                price = wholePart + "." + decimalPart;
                            } else {
                                price = wholePart;
                            }
                        } else {
                            // Estrategia 2: spans aria-hidden
                            List<WebElement> allPriceSpans = item.findElements(By.cssSelector("span[aria-hidden='true'] span"));
                            StringBuilder priceBuilder = new StringBuilder();
                            for (WebElement ps : allPriceSpans) {
                                String text = ps.getText().trim();
                                if (!text.isEmpty() && !text.equals("US$") && !text.equals(".")) {
                                    priceBuilder.append(text);
                                }
                            }
                            price = priceBuilder.length() > 0 ? priceBuilder.toString() : "N/A";
                        }
                    } catch (Exception e) {
                        price = "N/A";
                    }

                    // Agregar producto si tiene nombre y precio válido
                    if (!productName.isEmpty() && !price.equals("N/A")) {
                        String productInfo = String.format("  %d. %s - USD %s", productCount + 1, productName, price);
                        products.add(productInfo);
                        System.out.println(productInfo);
                        productCount++;
                    }

                } catch (Exception e) {
                    // Continuar con siguiente producto
                }
            }

            System.out.println("=".repeat(60) + "\n");

            if (products.isEmpty()) {
                System.out.println("  Advertencia: No se pudieron extraer productos.\n");
            }

        } catch (Exception e) {
            System.out.println("Error al obtener los primeros 5 productos: " + e.getMessage());
        }

        return products;
    }

        /** Tomar screenshot como evidencia */
    public void takeScreenshot(String caseNumber, Scenario scenario) {
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "CASO_" + caseNumber);
            System.out.println("📸 Screenshot adjuntado al reporte: CASO_" + caseNumber);
        } catch (Exception e) {
            System.out.println("⚠ Error al tomar screenshot: " + e.getMessage());
        }
    }

    /** Aplicar filtro de marca */
    public void applyBrandFilter(String brand) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(resultsContainer));
            By brandFilter = By.xpath("//span[text()='" + brand + "']");
            WebDriverWait brandWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement filterElement = brandWait.until(ExpectedConditions.elementToBeClickable(brandFilter));
            filterElement.click();
            System.out.println("✓ Filtro de marca aplicado: " + brand);
        } catch (Exception e) {
            System.out.println("⚠ Error al aplicar filtro de marca: " + e.getMessage());
        }
    }

    /** Aplica rango de precios: primero intenta inputs, si no existen usa slider */
    public void applyPriceRange(String min, String max) {
        try {
            if (driver.findElements(minPrice).size() > 0) {
                WebElement minInput = driver.findElement(minPrice);
                WebElement maxInput = driver.findElement(maxPrice);

                minInput.clear();
                minInput.sendKeys(min);

                maxInput.clear();
                maxInput.sendKeys(max);

                driver.findElement(applyPriceButton).click();
                System.out.println("✓ Rango de precios aplicado: $" + min + " - $" + max);
                try { Thread.sleep(500); } catch (InterruptedException e) { }
            } else {
                System.out.println("⚠ Inputs de precio no encontrados.");
            }
        } catch (Exception e) {
            System.out.println("⚠ Error al aplicar rango de precios: " + e.getMessage());
        }
    }

    /** Ordenar resultados */
    public void sortBy(String criterio) {
        try {
            WebElement dropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(sortDropdown)
            );

            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", dropdown
            );

            try {
                WebElement clickableDropdown = wait.until(
                    ExpectedConditions.elementToBeClickable(sortDropdown)
                );
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", clickableDropdown);
            } catch (Exception e) {
                Actions actions = new Actions(driver);
                actions.moveToElement(dropdown).click().perform();
            }

            WebElement optionElement = null;

            try {
                By option = By.xpath("//option[contains(text(),'" + criterio + "')]");
                optionElement = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(option));
                System.out.println("✓ Opción encontrada por contains(): " + criterio);
            } catch (Exception e1) {
                try {
                    List<WebElement> options = driver.findElements(By.xpath("//option"));
                    for (WebElement opt : options) {
                        String text = opt.getText().trim();
                        if (text.toLowerCase().contains(criterio.toLowerCase()) ||
                            criterio.toLowerCase().contains(text.toLowerCase().split("\\s+")[0])) {
                            optionElement = opt;
                            break;
                        }
                    }
                } catch (Exception e2) {
                    System.out.println("⚠ No se pudieron obtener las opciones del dropdown.");
                }
            }

            if (optionElement != null) {
                optionElement.click();
                System.out.println("✓ Ordenamiento aplicado: " + optionElement.getText());
                try { Thread.sleep(1000); } catch (InterruptedException e) { }
            }

        } catch (Exception e) {
            System.out.println("⚠ Error al ordenar resultados: " + e.getMessage());
        }
    }
}

   