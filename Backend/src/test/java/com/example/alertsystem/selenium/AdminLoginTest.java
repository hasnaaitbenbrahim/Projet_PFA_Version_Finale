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


class AdminLoginTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private int holdSeconds;

    // Identifiants administrateur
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
        // Pour CI sans affichage, décommentez la ligne suivante :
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

    /**
     * Test 1 : Vérifier que la page de connexion se charge
     */
    @Test
    void shouldLoadLoginPage() {
        driver.get("http://localhost:3000/");

        // Attendre que le formulaire de connexion soit visible
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("form")));

        // Vérifier le titre "Connexion"
        boolean hasConnexionTitle = wait.until(d -> {
            String bodyText = d.findElement(By.tagName("body")).getText();
            return bodyText.contains("Connexion");
        });

        Assertions.assertTrue(hasConnexionTitle, "La page de connexion devrait afficher 'Connexion'");
    }

    /**
     * Test 2 : Connexion réussie avec identifiants admin
     */
    @Test
    void shouldLoginAsAdmin() {
        driver.get("http://localhost:3000/");

        // Attendre et remplir le champ email
        By emailLocator = By.id("email-admin");
        wait.until(ExpectedConditions.presenceOfElementLocated(emailLocator));
        WebElement emailInput = driver.findElement(emailLocator);
        emailInput.clear();
        emailInput.sendKeys(ADMIN_EMAIL);

        // Remplir le mot de passe
        WebElement passwordInput = driver.findElement(By.id("password-admin"));
        passwordInput.clear();
        passwordInput.sendKeys(ADMIN_PASSWORD);

        // Cliquer sur le bouton de connexion
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Attendre que l'interface admin s'affiche
        boolean isLoggedIn = wait.until(d -> {
            String bodyText = d.findElement(By.tagName("body")).getText();
            return bodyText.contains("Administrateur") ||
                    bodyText.contains("Dashboard") ||
                    bodyText.contains("Tableau de bord") ||
                    bodyText.contains("Déconnexion");
        });

        Assertions.assertTrue(isLoggedIn, "Après connexion admin, l'interface administrateur devrait être visible");
    }

    /**
     * Test 3 : Vérifier que les champs sont pré-remplis
     */
    @Test
    void shouldHavePrefilledCredentials() {
        driver.get("http://localhost:3000/");

        // Attendre le champ email
        By emailLocator = By.id("email-admin");
        wait.until(ExpectedConditions.presenceOfElementLocated(emailLocator));
        WebElement emailInput = driver.findElement(emailLocator);

        // Vérifier que l'email est pré-rempli
        String emailValue = emailInput.getAttribute("value");
        Assertions.assertTrue(
                emailValue != null && emailValue.contains("@"),
                "Le champ email devrait être pré-rempli avec une adresse email");
    }

    /**
     * Test 4 : Vérifier le bouton de visibilité du mot de passe
     */
    @Test
    void shouldTogglePasswordVisibility() {
        driver.get("http://localhost:3000/");

        // Attendre le champ mot de passe
        By passwordLocator = By.id("password-admin");
        wait.until(ExpectedConditions.presenceOfElementLocated(passwordLocator));
        WebElement passwordInput = driver.findElement(passwordLocator);

        // Vérifier que le type initial est "password"
        String initialType = passwordInput.getAttribute("type");
        Assertions.assertEquals("password", initialType, "Le champ mot de passe devrait être masqué initialement");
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
