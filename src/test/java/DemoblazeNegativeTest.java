import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DemoblazeNegativeTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {

        // 🔕 Silenciar logs de WebDriverManager y CDP ANTES de cualquier cosa
        Logger.getLogger("org.openqa.selenium.devtools").setLevel(Level.OFF);
        Logger.getLogger("org.openqa.selenium.chromium").setLevel(Level.OFF);
        Logger.getLogger("org.openqa.selenium.edge").setLevel(Level.OFF);
        Logger.getLogger("org.openqa.selenium.firefox").setLevel(Level.OFF);
        System.setProperty("wdm.quiet", "true");

        WebDriverManager.chromedriver().setup();

        // 🔥 Opciones para evitar logs innecesarios
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("excludeSwitches",
                new String[]{"enable-logging"});
        options.addArguments("--disable-blink-features=AutomationControlled");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        driver.get("https://www.demoblaze.com");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Prueba negativa:
    // Intentar agregar producto inexistente
    @Test
    @Order(1)
    void testAgregarProductoInexistente() {

        Assertions.assertThrows(NoSuchElementException.class, () -> {
            driver.findElement(By.linkText("ProductoFalso")).click();
        });

    }

    // Prueba negativa:
    // Enviar formulario de contacto vacío
    @Test
    @Order(2)
    void testFormularioContactoVacio() {

        driver.findElement(By.linkText("Contact")).click();

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[text()='Send message']")));

        driver.findElement(By.xpath("//button[text()='Send message']")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        String alertText = alert.getText();

        Assertions.assertTrue(alertText.contains("Thanks"),
                "La alerta no contiene el mensaje esperado.");

        alert.accept();
    }

    // Prueba negativa:
    // Intentar eliminar producto que no está en carrito
    @Test
    @Order(3)
    void testEliminarProductoNoExistente() {

        driver.findElement(By.id("cartur")).click();

        Assertions.assertThrows(NoSuchElementException.class, () -> {
            driver.findElement(By.linkText("Delete")).click();
        });

    }

    // Prueba negativa:
    // Intentar capturar alerta sin hacer clic en "Add to cart"
    @Test
    @Order(4)
    void testCapturarAlertaSinAccion() {

        driver.findElement(By.linkText("Samsung galaxy s6")).click();

        Assertions.assertThrows(NoAlertPresentException.class, () -> {
            driver.switchTo().alert();
        });

    }
}