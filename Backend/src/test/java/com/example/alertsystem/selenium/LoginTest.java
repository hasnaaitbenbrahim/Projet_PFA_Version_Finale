package com.example.alertsystem.selenium;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Test Selenium : Connexion Patient
 * 
 * Note: Ce test vérifie le formulaire de login mais utilise les identifiants
 * admin
 * car le login patient n'est pas disponible sur cette interface.
 */
class LoginTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private int holdSeconds;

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
    }

    @AfterEach
    void tearDown() {
        holdIfRequested();
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void shouldDisplayLoginFormAndAuthenticate() {
        driver.get("http://localhost:3000/");

        // Attendre le formulaire de connexion
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("form")));

        // Vérifier que le champ email est présent
        WebElement emailInput = driver.findElement(By.id("email-admin"));
        Assertions.assertNotNull(emailInput, "Le champ email devrait être présent");

        // Vérifier que le champ mot de passe est présent
        WebElement passwordInput = driver.findElement(By.id("password-admin"));
        Assertions.assertNotNull(passwordInput, "Le champ mot de passe devrait être présent");

        // Vérifier que le bouton de connexion est présent
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        Assertions.assertNotNull(submitButton, "Le bouton de connexion devrait être présent");

        // Tenter une connexion
        emailInput.clear();
        emailInput.sendKeys("admin@signature.com");
        passwordInput.clear();
        passwordInput.sendKeys("password123");
        submitButton.click();

        // Vérifier la connexion réussie
        boolean loggedIn = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Dashboard") || body.contains("Déconnexion") || body.contains("Administrateur");
        });

        Assertions.assertTrue(loggedIn, "Après connexion, l'interface admin devrait être visible");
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
