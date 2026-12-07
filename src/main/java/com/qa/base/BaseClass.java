package com.qa.base;

import com.qa.utilities.ConfigReader;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseClass {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver webDriver = null;

        try {
            String browser = ConfigReader.getProperty("browser").trim().toLowerCase(Locale.ROOT);
            boolean headless = ConfigReader.getBooleanProperty("headless");

            switch (browser) {
                case "chrome":
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (headless) {
                        chromeOptions.addArguments("--headless=new");
                    }
                    chromeOptions.setExperimentalOption("prefs",
                            Map.of("profile.password_manager_leak_detection", false));
                    webDriver = new ChromeDriver(chromeOptions);
                    break;

                case "firefox":
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    if (headless) {
                        firefoxOptions.addArguments("-headless");
                    }
                    firefoxOptions.addPreference("signon.rememberSignons", false);
                    firefoxOptions.addPreference("signon.management.page.breach-alerts.enabled", false);
                    webDriver = new FirefoxDriver(firefoxOptions);
                    break;

                case "edge":
                    EdgeOptions edgeOptions = new EdgeOptions();
                    if (headless) {
                        edgeOptions.addArguments("--headless=new");
                    }
                    edgeOptions.setExperimentalOption("prefs", Map.of(
                            "credentials_enable_service", false,
                            "profile.password_manager_leak_detection", false));
                    webDriver = new EdgeDriver(edgeOptions);
                    break;

                default:
                    throw new IllegalArgumentException("Unsupported browser: " + browser);
            }

            // Save this test's browser before opening the site.
            driver.set(webDriver);
            webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
            webDriver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
            webDriver.manage().window().maximize();
            webDriver.get(ConfigReader.getProperty("baseUrl"));
        } catch (RuntimeException | Error setupError) {
            // Close a browser that started before setup failed.
            if (webDriver != null) {
                try {
                    webDriver.quit();
                } catch (RuntimeException cleanupError) {
                    setupError.addSuppressed(cleanupError);
                }
            }
            driver.remove();
            throw setupError;
        }
    }

    public static WebDriver getDriver() {
        WebDriver webDriver = driver.get();
        if (webDriver == null) {
            throw new IllegalStateException("WebDriver is not initialized for the current thread.");
        }
        return webDriver;
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws InterruptedException {
        WebDriver webDriver = driver.get();
        try {
            if (webDriver != null) {
            	Thread.sleep(4000);
                webDriver.quit();
            }
        } finally {
            driver.remove();
        }
    }
}
