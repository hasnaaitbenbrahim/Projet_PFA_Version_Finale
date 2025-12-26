package com.example.alertsystem.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Test Selenium : Vérifier que la page affiche des éléments relatifs aux
 * alertes.
 * Ce test se connecte en tant qu'admin pour accéder à la section alertes.
 */
class AlertesPresenceTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private int holdSeconds;

    private static final String ADMIN_EMAIL = "admin@signature.com";
    private static final String ADMIN_PASSWORD = "password123";

    @BeforeAll
    static void setupClass() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900");
        // options.addArguments("--headless=new", "--disable-gpu");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        holdSeconds = Integer.parseInt(System.getProperty("holdSeconds", "0"));

        // Se connecter avant le test
        loginAsAdmin();
    }

    @AfterEach
    void tearDown() {
        holdIfRequested();
        if (driver != null) {
            driver.quit();
        }
    }

    private void loginAsAdmin() {
        driver.get("http://localhost:3000/");

        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email-admin")));
        WebElement emailInput = driver.findElement(By.id("email-admin"));
        emailInput.clear();
        emailInput.sendKeys(ADMIN_EMAIL);

        WebElement passwordInput = driver.findElement(By.id("password-admin"));
        passwordInput.clear();
        passwordInput.sendKeys(ADMIN_PASSWORD);

        driver.findElement(By.cssSelector("button[type='submit']")).click();

        // Attendre la page admin
        wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Déconnexion") || body.contains("Dashboard");
        });
    }

    @Test
    void shouldDisplayAlertsSectionOrText() {
        // Vérifier que le dashboard contient une mention des alertes
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        boolean hasAlertsText = body.contains("alerte") || body.contains("alert");

        Assertions.assertTrue(hasAlertsText, "La page devrait afficher un titre ou du texte mentionnant les alertes.");
    }

    private void holdIfRequested() {
        if (holdSeconds > 0) {
            try {
                Thread.sleep(holdSeconds * 1000L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
