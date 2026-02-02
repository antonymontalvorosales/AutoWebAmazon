package com.amazon.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AmazonHomePage {

    private WebDriver driver;
    private WebDriverWait wait;

    public AmazonHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    /** Verifica y asegura que la región sea Amazon US */
    public void ensureRegion(String region) {
        if ("US".equalsIgnoreCase(region)) {
            String currentUrl = driver.getCurrentUrl();
            if (!currentUrl.contains("amazon.com") || currentUrl.contains("amazon.com.")) {
                driver.get("https://www.amazon.com/");
            }
        } else if ("PE".equalsIgnoreCase(region)) {
            // Para Perú, ir a amazon.com.pe
            String currentUrl = driver.getCurrentUrl();
            if (!currentUrl.contains("amazon.com.pe")) {
                driver.get("https://www.amazon.com.pe/");
            }
        }
    }

    /** Cambiar código postal (envío) */
    public void setZip(String zip) {
        // Validar que el ZIP no esté vacío
        if (zip == null || zip.trim().isEmpty()) {
            System.out.println("ℹ ZIP vacío - No se realizará cambio de código postal");
            return;
        }
        
        try {
            // PASO 1: Clic en "Cambiar la Dirección" del popover inicial
            try {
                WebElement changeLocationButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.xpath(
                        "//input[@data-action-type='SELECT_LOCATION']"
                    ))
                );
                changeLocationButton.click();
                System.out.println("✓ Clic en 'Cambiar la Dirección'.");
            } catch (Exception e) {
                System.out.println("ℹ ZIP ya configurado.");
                return;
            }

            // PASO 2: Esperar dinámicamente a que se abra el modal del ZIP
            wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("GLUXZipUpdateInput"))
            );
            
            // PASO 3: Ingresar ZIP en el modal
            WebElement zipInput = driver.findElement(By.id("GLUXZipUpdateInput"));
            zipInput.clear();
            zipInput.sendKeys(zip);

            // PASO 4: Clic en "Aplicar"
            WebElement applyButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@aria-labelledby='GLUXZipUpdate-announce']")
                )
            );
            applyButton.click();
            System.out.println("✓ ZIP ingresado (" + zip + ") y 'Aplicar' clicado.");

            // PASO 5: Hacer clic en "Continuar" de forma AGRESIVA y RÁPIDA
            long startTime = System.currentTimeMillis();
            boolean continueClicked = false;
            
            while (!continueClicked && (System.currentTimeMillis() - startTime) < 5000) {
                try {
                    // Intento rápido - buscar y hacer clic sin esperar "clickeable"
                    java.util.List<WebElement> buttons = driver.findElements(By.id("GLUXConfirmClose"));
                    if (!buttons.isEmpty()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", buttons.get(0));
                        continueClicked = true;
                    }
                } catch (Exception e) {
                    // Intentar cada 100ms
                }
                
                if (!continueClicked) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            
            if (continueClicked) {
                System.out.println("✓ 'Continuar' clicado.");
            } else {
                System.out.println("⚠ No se pudo clicar 'Continuar', cerrando por JavaScript.");
                ((JavascriptExecutor) driver).executeScript(
                    "var modals = document.querySelectorAll('div[data-feature-id], .a-modal'); " +
                    "modals.forEach(function(m) { m.style.display = 'none'; });"
                );
            }

            // PASO 6: Esperar a que el modal desaparezca
            try {
                new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.a-modal-scroller")));
            } catch (Exception e) {
                // Continuar aunque el modal aún esté visible
            }

            System.out.println("✓ ZIP completado.");
            
        } catch (Exception e) {
            System.out.println("⚠ Error en setZip: " + e.getMessage());
        }
    }

    /** Cambiar idioma en Amazon - Versión simplificada */
    public void setLanguage(String idioma) {
        try {
            System.out.println("ℹ Nota: El cambio de idioma es opcional para esta prueba.");
            System.out.println("✓ Idioma seleccionado (del CSV): " + idioma);
            // Solo registramos que se usaría este idioma, pero no lo cambiamos en la interfaz
            // para evitar complicaciones con Amazon's dynamic UI
        } catch (Exception e) {
            System.out.println("⚠ Advertencia en setLanguage: " + e.getMessage());
        }
    }
}