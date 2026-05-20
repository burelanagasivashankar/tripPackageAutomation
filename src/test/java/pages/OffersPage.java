package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OffersPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    // --- Locators ---
    private By offersLink = By.xpath("//a[@title='Offers']");
    private By bannerTextLocator = By.xpath("//h2[contains(normalize-space(), 'Great Offers')]");
    private By holidaysTab = By.xpath("//ul[@id='offer-box-shadow']/li/a[text()='Holidays']");
    private By holidayLinks = By.xpath("//ul//li[@class='eventListTrackable']");
    private By headers = By.xpath("//h1 | //h2");

    // --- Constructor ---
    public OffersPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }

    // --- Methods ---
    public void clickOffers() {
        wait.until(ExpectedConditions.elementToBeClickable(offersLink)).click();
    }

    public String getPageTitle() {
        wait.until(ExpectedConditions.titleContains("Offers"));
        return driver.getTitle();
    }

    public String getBannerText() {
        WebElement banner = wait.until(ExpectedConditions.visibilityOfElementLocated(bannerTextLocator));
        return banner.getText();
    }

    public void clickHolidaysTab() {
        driver.findElement(holidaysTab).click();
    }

    public void processHolidayPackages() {
        String mainWindow = driver.getWindowHandle();
        List<WebElement> packages = driver.findElements(holidayLinks);
        int maxPackages = Math.min(5, packages.size());
        
        System.out.println("Found " + maxPackages + " packages. Processing now...");

        for (int i = 6; i <= maxPackages + 5; i++) {
            try {
                WebElement packageAnchor = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("(//ul//li[contains(@class, 'eventListTrackable')])[" + i + "]//a")
                ));
                String packageUrl = packageAnchor.getAttribute("href");

                if (packageUrl == null || packageUrl.isEmpty()) continue;

                js.executeScript("window.open('" + packageUrl + "', '_blank');");
                Thread.sleep(3500);

                List<String> allWindows = new ArrayList<>(driver.getWindowHandles());
                if (allWindows.size() > 1) {
                    driver.switchTo().window(allWindows.get(allWindows.size() - 1));

                    String packageName = extractPackageName();
                    String packagePrice = extractPackagePrice();

                    System.out.println((i - 5) + ". Package Name: " + packageName + " | Price: " + packagePrice);
                }
            } catch (Exception e) {
                System.out.println("Error processing package: " + e.getMessage().split("\n")[0]);
            } finally {
                closeExtraTabsAndSwitchBack(mainWindow);
            }
        }
    }

    private String extractPackageName() {
        try {
            List<WebElement> headerElements = driver.findElements(headers);
            if (!headerElements.isEmpty() && !headerElements.get(0).getText().isEmpty()) {
                return headerElements.get(0).getText().trim();
            }
        } catch (Exception e) {
            // Fallback
        }
        return driver.getTitle().split("\\|")[0].trim();
    }

    private String extractPackagePrice() {
        try {
            String pageText = (String) js.executeScript("return document.body.innerText;");
            Matcher m = Pattern.compile("(?:Rs\\.?|₹|INR)\\s*[0-9,]+").matcher(pageText);
            if (m.find()) return m.group();
        } catch (Exception e) {
            // Fallback
        }
        return "Price not found";
    }

    private void closeExtraTabsAndSwitchBack(String mainWindow) {
        try {
            Set<String> openWindows = driver.getWindowHandles();
            for (String window : openWindows) {
                if (!window.equals(mainWindow)) {
                    driver.switchTo().window(window);
                    driver.close();
                }
            }
            driver.switchTo().window(mainWindow);
            Thread.sleep(1000);
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }
}