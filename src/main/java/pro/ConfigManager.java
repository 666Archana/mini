package pro;
 
import java.io.FileInputStream;
 
import java.util.Properties;
 
public class ConfigManager {
 
    private final Properties prop = new Properties();
 
    public ConfigManager() {
 
        try {
 
            prop.load(new FileInputStream("src/test/resources/config.properties"));
 
        } catch (Exception e) {
 
            throw new RuntimeException("Unable to load config.properties", e);
 
        }
 
    }
 
    public String[] getBrowsers() {
 
        return prop.getProperty("browsers", "chrome").split(",");
 
    }
 
}
 
 