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
 * Smoke test Selenium pour vérifier que la page d'accueil du front React est
 * accessible.
 * Ce test vérifie la page de login puis se connecte pour accéder au dashboard.
 */
class HomeSmokeTest {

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
    }

    @AfterEach
    void tearDown() {
        holdIfRequested();
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void shouldLoadLoginPageAndAuthenticate() {
        driver.get("http://localhost:3000/");

        // Vérifier que la page de connexion se charge
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("form")));

        // Vérifier que le titre "Connexion" est affiché
        String bodyText = driver.findElement(By.tagName("body")).getText();
        boolean hasLoginTitle = bodyText.contains("Connexion") || bodyText.contains("Se connecter");
        Assertions.assertTrue(hasLoginTitle, "La page de login devrait afficher 'Connexion'");

        // Se connecter
        WebElement emailInput = driver.findElement(By.id("email-admin"));
        emailInput.clear();
        emailInput.sendKeys(ADMIN_EMAIL);

        WebElement passwordInput = driver.findElement(By.id("password-admin"));
        passwordInput.clear();
        passwordInput.sendKeys(ADMIN_PASSWORD);

        driver.findElement(By.cssSelector("button[type='submit']")).click();

        // Vérifier que le dashboard s'affiche après connexion
        boolean loggedIn = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText().toLowerCase();
            return body.contains("patient") || body.contains("médecin") || body.contains("alerte")
                    || body.contains("dashboard");
        });

        Assertions.assertTrue(loggedIn,
                "Après connexion, le dashboard avec patients/médecins/alertes devrait s'afficher");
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
