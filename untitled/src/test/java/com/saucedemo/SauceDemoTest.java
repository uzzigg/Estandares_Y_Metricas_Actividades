package com.saucedemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SauceDemoTest {

    private WebDriver driver;
    private WebDriverWait wait;

    String[] usuarios = {
            "standard_user",
            "locked_out_user",
            "problem_user",
            "performance_glitch_user",
            "error_user",
            "visual_user"
    };

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    public void tearDown() {
        driver.quit();
    }

    @Test
    public void testLoginConTodosLosUsuarios() {

        for (String usuario : usuarios) {

            driver.get("https://www.saucedemo.com/");

            driver.findElement(By.id("user-name")).sendKeys(usuario);
            driver.findElement(By.id("password")).sendKeys("secret_sauce");
            driver.findElement(By.id("login-button")).click();

            if (usuario.equals("locked_out_user")) {

                WebElement error = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']"))
                );

                Assertions.assertTrue(error.isDisplayed());
                System.out.println("Usuario bloqueado validado correctamente");

            } else {

                wait.until(ExpectedConditions.presenceOfElementLocated(By.id("inventory_container")));
                Assertions.assertTrue(driver.getTitle().contains("Swag Labs"));

                System.out.println("Login exitoso con: " + usuario);

                driver.navigate().back();
            }
        }
    }
}