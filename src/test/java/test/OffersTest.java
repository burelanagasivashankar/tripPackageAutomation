package test;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.OffersPage;
import utils.ConfigReader;

public class OffersTest extends BaseTest {

    @Test
    public void testHolidayPackagesWorkflow() {
        // 1. Initialize the Page Object
        OffersPage offersPage = new OffersPage(driver);

        // 2. Navigate and Click Offers
        System.out.println("Clicking on Offers...");
        offersPage.clickOffers();

        // 3. Validate Title
        System.out.println("Validating Page Title...");
        String actualTitle = offersPage.getPageTitle();
        String expectedTitle = ConfigReader.getProperty("expectedTitle");
        Assert.assertTrue(actualTitle.contains(expectedTitle), "Title validation failed!");
        System.out.println("Title Validation Passed!");

        // 4. Validate Banner Text
        System.out.println("Checking Banner Text...");
        String actualBannerText = offersPage.getBannerText();
        String expectedBannerText = ConfigReader.getProperty("bannerExpectedText");
        Assert.assertTrue(actualBannerText.contains(expectedBannerText), "Banner text validation failed!");
        System.out.println("Banner text validation passed.");

        // 5. Capture Screenshot 
        captureScreenshot("OffersPage_Screenshot.png");

        // 6. Click Holidays and Process Packages
        System.out.println("Clicking on Holidays Tab...");
        offersPage.clickHolidaysTab();
        offersPage.processHolidayPackages();
    }
}