package pro;


import java.time.Duration;
 
import java.util.Set;
 
import org.openqa.selenium.Alert;
 
import org.openqa.selenium.By;
 
import org.openqa.selenium.JavascriptExecutor;
 
import org.openqa.selenium.WebDriver;
 
import org.openqa.selenium.WebElement;
 
import org.openqa.selenium.chrome.ChromeDriver;
 
import org.openqa.selenium.interactions.Actions;
 
import org.openqa.selenium.support.ui.ExpectedConditions;
 
import org.openqa.selenium.support.ui.WebDriverWait;
 
//import io.github.bonigarcia.wdm.WebDriverManager;
 
public class AlertHandling {
 
    static WebDriver driver;
 
    static WebDriverWait wait;
 
    public static void main(String[] args) {
 
        setupDriver();
 
        try {
 
            launchApplication();
 
            handleSignInAlert();
 
            handleForgotPasswordAlert();
 
            handlePrivacyPolicyWindow();
 
        } catch (Exception e) {
 
            System.out.println("Exception occurred: " + e.getMessage());
 
        } finally {
 
            driver.quit();
 
            System.out.println("Browser closed successfully.");
 
        }
 
    }
 
    // ================= DRIVER SETUP =================
 
    /*public static void setupDriver() {
 
        WebDriverManager.chromedriver().setup();
 
        driver = new ChromeDriver();
 
        driver.manage().window().maximize();
 
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
 
    }*/
 
    public static void setupDriver() {
 
        // Disable WebDriverManager logs
 
       // System.setProperty("wdm.quiet", "true");
 
        //System.setProperty("wdm.cachePath", "C:\\wdm-cache");
 
        //WebDriverManager.chromedriver().setup();
 
        //WebDriverManager.chromedriver().avoidBrowserDetection().setup();
 
 
        //driver = new ChromeDriver();
 
        //driver.manage().window().maximize();
 
        //wait = new WebDriverWait(driver, Duration.ofSeconds(10));
 
 
    	 // Selenium Manager will automatically manage driver
 
        driver = new ChromeDriver();
 
        driver.manage().window().maximize();
 
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
 
    }
 
    // ================= LAUNCH SITE =================
 
    public static void launchApplication() {
 
        driver.get("https://mail.rediff.com/cgi-bin/login.cgi");
 
        System.out.println("Application Launched Successfully");
 
    }
 
    // ================= SIGN IN ALERT =================
 
    public static void handleSignInAlert() {
 
 
        driver.findElement(By.name("login")).clear();
 
        driver.findElement(By.name("passwd")).clear();
 
        driver.findElement(By.name("proceed")).click();
 
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
 
        String alertText = alert.getText();
 
        System.out.println("Sign In Alert Message: " + alertText);
 
        if (alertText.contains("Please enter a valid user name")) {
 
            System.out.println("Correct Alert Displayed for Sign In");
 
        } else {
 
            System.out.println("Incorrect Alert Message");
 
        }
 
        alert.accept();
 
    }
 
    // ================= FORGOT PASSWORD ALERT =================
 
    public static void handleForgotPasswordAlert() {
 
        //driver.findElement(By.linkText("Forgot Password?")).click();
 
    	WebElement clickforgotpasswordLink = driver.findElement(By.linkText("Forgot password?"));
 
	    clickforgotpasswordLink.click();
 
        driver.findElement(By.name("next")).click();
 
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
 
        String alertText = alert.getText();
 
        System.out.println("Forgot Password Alert Message: " + alertText);
 
        if (alertText.contains("Please enter your email ID")) {
 
            System.out.println("Correct Alert Displayed for Forgot Password");
 
        } else {
 
            System.out.println("Incorrect Alert Message");
 
        }
 
        alert.accept();
 
        driver.navigate().back();
 
    }
 
    // ================= PRIVACY POLICY WINDOW =================
 
    public static void handlePrivacyPolicyWindow() {
 
        // Ensure we are on Sign-In page
 
        wait.until(ExpectedConditions.titleContains("Rediffmail"));
 
        // Scroll down to bottom of page
 
        JavascriptExecutor js = (JavascriptExecutor) driver;
 
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
 
        System.out.println("Scrolled to bottom of page");
 
        // Store parent window
 
        String parentWindow = driver.getWindowHandle();
 
        // Click Privacy Policy (reliable via JS in sticky footers)
 
        WebElement privacyLink = wait.until(
 
                ExpectedConditions.elementToBeClickable(By.linkText("Privacy Policy")));
 
        js.executeScript("arguments[0].click();", privacyLink);
 
        // Wait until the new tab opens
 
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
 
        // Switch to the new (child) tab
 
        Set<String> allWindows = driver.getWindowHandles();
 
        String childWindow = null;
 
        for (String window : allWindows) {
 
            if (!window.equals(parentWindow)) {
 
                childWindow = window;
 
                break;
 
            }
 
        }
 
        if (childWindow == null) {
 
            throw new RuntimeException("Privacy Policy tab did not open.");
 
        }
 
        driver.switchTo().window(childWindow);
 
        // Verify child tab title
 
        String childTitle = driver.getTitle();
 
        System.out.println("New Tab Title: " + childTitle);
 
        if (childTitle != null && !childTitle.isEmpty()) {
 
            System.out.println("Privacy Policy opened in new tab successfully");
 
        } else {
 
            System.out.println("Privacy Policy NOT opened properly");
 
        }
 
        // Close only the child tab
 
        driver.close();
 
        System.out.println("Privacy policy tab closed");
 
        // Wait until we’re back to one window and switch back to parent
 
        wait.until(ExpectedConditions.numberOfWindowsToBe(1));
 
        driver.switchTo().window(parentWindow);
 
        System.out.println("Switched back to parent window");
 
    }
 
}