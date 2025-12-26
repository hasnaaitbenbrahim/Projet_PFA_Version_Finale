package com.example.alertsystem.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Test Selenium : Recherche de Patients
 * 
 * Ce test se connecte en tant qu'admin puis vérifie l'affichage de la liste des
 * patients.
 */
class PatientsSearchTest {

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
    void shouldDisplayPatientsListAfterNavigation() {
        // Naviguer vers la section Patients
        List<WebElement> allClickable = driver.findElements(By.cssSelector("button, a, [role='button']"));
        for (WebElement el : allClickable) {
            if (el.getText().contains("Patient")) {
                el.click();
                break;
            }
        }

        // Vérifier que la section Patients s'affiche
        boolean hasPatientContent = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText().toLowerCase();
            return body.contains("patient");
        });

        Assertions.assertTrue(hasPatientContent, "La page devrait afficher la liste des patients");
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
