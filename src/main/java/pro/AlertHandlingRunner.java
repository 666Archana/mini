package pro;

import java.time.Duration;
import java.util.List;
import java.util.Set;
 
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
 
public class AlertHandlingRunner {
 
    public static void main(String[] args) {
 
        ConfigManager config = new ConfigManager();
        List<TestDataReader.TestRow> rows = TestDataReader.readCsv();
 
        for (String browser : config.getBrowsers()) {
            System.out.println("\n=== Running on browser: " + browser + " ===");
            WebDriver driver = DriverFactory.getDriver(browser);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            try {
                AlertHandling.driver = driver;
                AlertHandling.wait = wait;
 
                for (TestDataReader.TestRow row : rows) {
                    System.out.println("\n--- Test: " + row.testName + " ---");
 
                    driver.get("https://mail.rediff.com/cgi-bin/login.cgi");
 
                    // Sign-in alert
                    driver.findElement(By.name("login")).clear();
                    driver.findElement(By.name("passwd")).clear();
                    driver.findElement(By.name("proceed")).click();
 
                    Alert signInAlert = wait.until(ExpectedConditions.alertIsPresent());
                    String actualSigninText = signInAlert.getText();
                    System.out.println("Actual Sign-in Alert: " + actualSigninText);
                    System.out.println("Expected Sign-in Alert: " + row.expectedSigninAlert);
                    if (actualSigninText.contains(row.expectedSigninAlert)) {
                        System.out.println("[PASS] Sign-in alert matched expected text");
                    } else {
                        System.out.println("[FAIL] Sign-in alert did not match expected text");
                    }
                    signInAlert.accept();
 
                    // Forgot password alert
                    driver.findElement(By.linkText("Forgot password?")).click();
                    driver.findElement(By.name("next")).click();
 
                    Alert forgotAlert = wait.until(ExpectedConditions.alertIsPresent());
                    String actualForgotText = forgotAlert.getText();
                    System.out.println("Actual Forgot Alert: " + actualForgotText);
                    System.out.println("Expected Forgot Alert: " + row.expectedForgotAlert);
                    if (actualForgotText.contains(row.expectedForgotAlert)) {
                        System.out.println("[PASS] Forgot alert matched expected text");
                    } else {
                        System.out.println("[FAIL] Forgot alert did not match expected text");
                    }
                    forgotAlert.accept();
 
                    driver.navigate().back();
 
                    // Privacy Policy (optional smoke)
                    try {
                        wait.until(ExpectedConditions.titleContains("Rediffmail"));
                        ((JavascriptExecutor) driver)
                                .executeScript("window.scrollTo(0, document.body.scrollHeight);");
                        String parent = driver.getWindowHandle();
                        WebElement link = wait.until(
                                ExpectedConditions.elementToBeClickable(By.linkText("Privacy Policy")));
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
 
                        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
                        Set<String> wins = driver.getWindowHandles();
                        String child = wins.stream().filter(w -> !w.equals(parent)).findFirst().orElse(null);
                        if (child != null) {
                            driver.switchTo().window(child);
                            System.out.println("Privacy Policy Title: " + driver.getTitle());
                            driver.close();
                            driver.switchTo().window(parent);
                            System.out.println("[INFO] Privacy Policy tab opened & closed");
                        } else {
                            System.out.println("[WARN] Privacy Policy tab did not open");
                        }
                    } catch (Exception pe) {
                        System.out.println("[WARN] Privacy Policy check skipped: " + pe.getMessage());
                    }
                }
 
            } catch (Exception e) {
                System.out.println("Run failed on " + browser + ": " + e.getMessage());
            } finally {
                driver.quit();
                System.out.println("Closed: " + browser);
            }
        }
        System.out.println("\nAll runs completed.");
    }
}