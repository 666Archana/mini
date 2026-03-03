package pro;
 
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
 
public class DriverFactory {
 
    public static WebDriver getDriver(String browser) {
        if (browser == null) browser = "chrome";
 
        switch (browser.trim().toLowerCase()) {
            case "edge": {
                EdgeOptions eo = new EdgeOptions();
                eo.addArguments("--start-maximized");
                return new EdgeDriver(eo);
            }
            case "chrome":
            default: {
                ChromeOptions co = new ChromeOptions();
                co.addArguments("--start-maximized");
                return new ChromeDriver(co);
            }
        }
    }
}