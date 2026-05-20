package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class BrowserFactory {
    public static WebDriver getDriver(String browserType) {
        WebDriver driver;
        if (browserType.equalsIgnoreCase("firefox")) {
            driver = new FirefoxDriver();
        } else {
            // Defaults to Chrome
            driver = new ChromeDriver();
        }
        return driver;
    }
}