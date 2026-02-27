package com.saucedemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class SauceDemoSelenium {

    private static final Logger log = LoggerFactory.getLogger(SauceDemoSelenium.class);

    public static void main(String[] args) {

        String[] usuarios = {
                "standard_user",
                "locked_out_user",
                "problem_user",
                "performance_glitch_user",
                "error_user",
                "visual_user"
        };

        WebDriverManager.chromedriver().setup();

        for (String usuario : usuarios) {

            WebDriver driver = null;

            try {

                log.info("===============================================");
                log.info("Iniciando prueba con usuario: {}", usuario);

                driver = new ChromeDriver();
                driver.manage().window().maximize();

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

                driver.get("https://www.saucedemo.com/");

                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));

                driver.findElement(By.id("user-name")).sendKeys(usuario);
                driver.findElement(By.id("password")).sendKeys("secret_sauce");
                driver.findElement(By.id("login-button")).click();

                if (usuario.equals("locked_out_user")) {

                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("[data-test='error']")));

                    log.warn("Usuario bloqueado detectado correctamente: {}", usuario);

                } else {

                    // 🔥 Timeout especial para performance_glitch_user
                    if (usuario.equals("performance_glitch_user")) {

                        new WebDriverWait(driver, Duration.ofSeconds(30))
                                .until(ExpectedConditions.visibilityOfElementLocated(
                                        By.id("inventory_container")));

                    } else {

                        wait.until(ExpectedConditions.visibilityOfElementLocated(
                                By.id("inventory_container")));
                    }

                    log.info("Login exitoso con usuario: {}", usuario);
                }

            } catch (Exception e) {

                log.error("Error con usuario {}: {}", usuario, e.getMessage());

            } finally {

                if (driver != null) {
                    driver.quit();
                }
            }
        }

        log.info("Ejecución finalizada correctamente.");
    }
}