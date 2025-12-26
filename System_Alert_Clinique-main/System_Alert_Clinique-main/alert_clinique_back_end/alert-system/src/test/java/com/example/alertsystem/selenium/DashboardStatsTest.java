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
import java.util.List;

/**
 * Test Selenium : Vérification des statistiques du Dashboard Admin
 * 
 * Ce test vérifie que le dashboard admin affiche des statistiques.
 */
class DashboardStatsTest {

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

        // Se connecter avant chaque test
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
            return body.contains("Déconnexion") || body.contains("Dashboard") || body.contains("Administrateur");
        });
    }

    /**
     * Test 1 : Vérifier que le dashboard est chargé
     */
    @Test
    void shouldDisplayDashboard() {
        String body = driver.findElement(By.tagName("body")).getText();
        boolean hasDashboard = body.contains("Dashboard") || body.contains("Tableau")
                || body.contains("Administrateur");
        Assertions.assertTrue(hasDashboard, "Le dashboard devrait être affiché après connexion");
    }

    /**
     * Test 2 : Vérifier la présence de cartes statistiques (éléments visuels)
     */
    @Test
    void shouldDisplayStatCards() {
        List<WebElement> cards = driver
                .findElements(By.cssSelector("div[class*='rounded'], div[class*='shadow'], div[class*='bg-']"));
        Assertions.assertTrue(cards.size() >= 1, "Le dashboard devrait contenir des éléments de type carte");
    }

    /**
     * Test 3 : Vérifier que le contenu patient est présent
     */
    @Test
    void shouldDisplayPatientInfo() {
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        boolean hasPatient = body.contains("patient");
        Assertions.assertTrue(hasPatient, "Le dashboard devrait mentionner les patients");
    }

    /**
     * Test 4 : Vérifier que le contenu médecin est présent
     */
    @Test
    void shouldDisplayDoctorInfo() {
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        boolean hasDoctor = body.contains("médecin") || body.contains("docteur");
        Assertions.assertTrue(hasDoctor, "Le dashboard devrait mentionner les médecins");
    }

    /**
     * Test 5 : Vérifier que le contenu alerte est présent
     */
    @Test
    void shouldDisplayAlertInfo() {
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        boolean hasAlert = body.contains("alerte") || body.contains("alert");
        Assertions.assertTrue(hasAlert, "Le dashboard devrait mentionner les alertes");
    }

    /**
     * Test 6 : Vérifier la présence du sidebar de navigation
     */
    @Test
    void shouldDisplayNavigationSidebar() {
        String body = driver.findElement(By.tagName("body")).getText();
        boolean hasNav = body.contains("Dashboard") || body.contains("Patients") || body.contains("Médecins")
                || body.contains("Alertes");
        Assertions.assertTrue(hasNav, "Le sidebar de navigation devrait être visible");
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
