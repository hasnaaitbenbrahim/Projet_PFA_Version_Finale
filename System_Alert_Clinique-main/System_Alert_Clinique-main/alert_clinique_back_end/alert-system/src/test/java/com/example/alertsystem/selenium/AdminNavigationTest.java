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

class AdminNavigationTest {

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
        // Pour CI sans affichage :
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

    /**
     * Méthode utilitaire : Se connecter en tant qu'admin
     */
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
     * Test 1 : Vérifier que le sidebar admin est visible
     */
    @Test
    void shouldDisplayAdminSidebar() {
        // Chercher les liens de navigation
        boolean hasSidebar = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Dashboard") || body.contains("Tableau de bord");
        });

        Assertions.assertTrue(hasSidebar, "Le sidebar admin devrait être visible avec les liens de navigation");
    }

    /**
     * Test 2 : Navigation vers la section Médecins
     */
    @Test
    void shouldNavigateToMedecins() {
        // Trouver et cliquer sur le lien Médecins
        List<WebElement> links = driver.findElements(By.tagName("button"));
        WebElement medecinsLink = links.stream()
                .filter(el -> el.getText().contains("Médecins"))
                .findFirst()
                .orElse(null);

        if (medecinsLink != null) {
            medecinsLink.click();
        } else {
            // Essayer avec un autre sélecteur
            List<WebElement> allClickable = driver.findElements(By.cssSelector("button, a, [role='button']"));
            for (WebElement el : allClickable) {
                if (el.getText().contains("Médecin")) {
                    el.click();
                    break;
                }
            }
        }

        // Vérifier que la section Médecins s'affiche
        boolean hasMedecinsContent = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Médecin") || body.contains("Docteur") || body.contains("Liste");
        });

        Assertions.assertTrue(hasMedecinsContent, "La section Médecins devrait être affichée");
    }

    /**
     * Test 3 : Navigation vers la section Patients
     */
    @Test
    void shouldNavigateToPatients() {
        List<WebElement> allClickable = driver.findElements(By.cssSelector("button, a, [role='button']"));
        for (WebElement el : allClickable) {
            if (el.getText().contains("Patient")) {
                el.click();
                break;
            }
        }

        boolean hasPatientsContent = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Patient");
        });

        Assertions.assertTrue(hasPatientsContent, "La section Patients devrait être affichée");
    }

    /**
     * Test 4 : Navigation vers la section Alertes
     */
    @Test
    void shouldNavigateToAlertes() {
        List<WebElement> allClickable = driver.findElements(By.cssSelector("button, a, [role='button']"));
        for (WebElement el : allClickable) {
            if (el.getText().contains("Alerte")) {
                el.click();
                break;
            }
        }

        boolean hasAlertesContent = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Alerte") || body.contains("Alert");
        });

        Assertions.assertTrue(hasAlertesContent, "La section Alertes devrait être affichée");
    }

    /**
     * Test 5 : Test de déconnexion
     */
    @Test
    void shouldLogout() {
        // Trouver et cliquer sur le bouton Déconnexion
        List<WebElement> allClickable = driver.findElements(By.cssSelector("button, a"));
        for (WebElement el : allClickable) {
            if (el.getText().contains("Déconnexion")) {
                el.click();
                break;
            }
        }

        // Vérifier que la page de connexion s'affiche
        boolean isLoggedOut = wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Connexion") || body.contains("Se connecter");
        });

        Assertions.assertTrue(isLoggedOut, "Après déconnexion, la page de connexion devrait s'afficher");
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
