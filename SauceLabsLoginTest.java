package Locator;

import java.io.File;
import java.time.Duration;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SauceLabsLoginTest {
	WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
        System.out.println("Opened SauceDemo login page");
    }

    @Test(priority = 1)
    public void loginTest() {
        try {
            driver.findElement(By.id("user-name")).sendKeys("standard_user");
            driver.findElement(By.id("password")).sendKeys("secret_sauce");
            driver.findElement(By.id("login-button")).click();

            // Verify login successful
            String expectedUrl = "https://www.saucedemo.com/inventory.html";
            Assert.assertEquals(driver.getCurrentUrl(), expectedUrl, "Login failed!");

            System.out.println("Login successful");
        } catch (Exception e) {
            captureScreenshot("loginTest");
            Assert.fail("Login Test Failed: " + e.getMessage());
        }
    }

    @Test(priority = 2)
    public void addProductToCartTest() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollBy(0,500)");

            WebElement product = driver.findElement(By.xpath("//div[text()='Test.allTheThings() T-Shirt (Red)']"));
            product.click();
            System.out.println("Selected product displayed");

            // FIXED: Correct Add-to-Cart locator
            WebElement addToCart = driver.findElement(By.xpath("//button[text()='Add to cart']"));
            addToCart.click();

            driver.findElement(By.className("shopping_cart_link")).click();

            // Verify product in cart
            WebElement cartItem = driver.findElement(By.xpath("//div[text()='Test.allTheThings() T-Shirt (Red)']"));
            Assert.assertTrue(cartItem.isDisplayed(), "Product not added to cart!");

            System.out.println("Product added to cart successfully");
        } catch (Exception e) {
            captureScreenshot("addProductToCartTest");
            Assert.fail("Add Product Test Failed: " + e.getMessage());
        }
    }

    @Test(priority = 3)
    public void checkoutTest() {
        try {
            driver.findElement(By.id("checkout")).click();

            driver.findElement(By.id("first-name")).sendKeys("Pranitha");
            driver.findElement(By.id("last-name")).sendKeys("Regalla");

            // FIXED: Correct postal code ID
            WebElement postalCode = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("postal-code")));
            postalCode.sendKeys("582001");

            driver.findElement(By.id("continue")).click();

            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollBy(0,500)");

            WebElement finishButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("finish")));
            finishButton.click();

            WebElement thankYou = driver.findElement(By.xpath("//h2[text()='THANK YOU FOR YOUR ORDER']"));
            Assert.assertTrue(thankYou.isDisplayed(), "Checkout failed!");

            driver.findElement(By.id("back-to-products")).click();

            System.out.println("Checkout completed successfully");
        } catch (Exception e) {
            captureScreenshot("checkoutTest");
            Assert.fail("Checkout Test Failed: " + e.getMessage());
        }
    }

    // Screenshot method
    public void captureScreenshot(String methodName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);
            File destination = new File("Screenshots/" + methodName + ".png");
            FileUtils.copyFile(source, destination);
            System.out.println("Screenshot captured for: " + methodName);
        } catch (Exception e) {
            System.out.println("Failed to capture screenshot: " + e.getMessage());
        }
    }

    @AfterClass
    public void teardown() {
        driver.quit();
        System.out.println("Browser closed, execution done");
    }
}


