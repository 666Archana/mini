package pro;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class TestDataReader {

    public static class TestRow {
        public final String testName;
        public final String expectedSigninAlert;
        public final String expectedForgotAlert;

        public TestRow(String testName, String expectedSigninAlert, String expectedForgotAlert) {
            this.testName = testName;
            this.expectedSigninAlert = expectedSigninAlert;
            this.expectedForgotAlert = expectedForgotAlert;
        }
    }

    public static List<TestRow> readCsv() {
        List<TestRow> rows = new ArrayList<>();

        // Try classpath: main resources
        InputStream is = TestDataReader.class.getClassLoader().getResourceAsStream("testdata.csv");

        // If not found, try test resources folder explicitly (IDE/Maven test runs)
        if (is == null) {
            is = TestDataReader.class.getClassLoader().getResourceAsStream("pro/testdata.csv"); // in case you placed under a package folder
        }

        // Last resort: try relative file path for local runs
        if (is == null) {
            File fallback = Paths.get("src", "test", "resources", "testdata.csv").toFile();
            if (!fallback.exists()) {
                fallback = Paths.get("src", "main", "resources", "testdata.csv").toFile();
            }
            if (fallback.exists()) {
                try {
                    is = new FileInputStream(fallback);
                    System.out.println("[INFO] Loaded testdata.csv from file: " + fallback.getPath());
                } catch (Exception e) {
                    throw new RuntimeException("Found testdata.csv but failed to open: " + fallback.getPath(), e);
                }
            }
        }

        if (is == null) {
            throw new RuntimeException("testdata.csv NOT found on classpath or file system.\n" +
                    "Checked: classpath root, classpath 'pro/', src/test/resources/, src/main/resources/.\n" +
                    "Place testdata.csv under src/main/resources/ (recommended) or src/test/resources/.");
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) { header = false; continue; }
                if (line.trim().isEmpty()) continue;

                // naive split is OK as long as no commas inside fields
                String[] p = line.split(",", -1);
                if (p.length >= 3) {
                    rows.add(new TestRow(p[0].trim(), p[1].trim(), p[2].trim()));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to read testdata.csv: " + e.getMessage(), e);
        }

        if (rows.isEmpty()) {
            System.out.println("[WARN] No rows in testdata.csv after header. Falling back to DEFAULT.");
            rows.add(new TestRow("DEFAULT", "Please enter a valid user name", "Please enter your email ID"));
        } else {
            System.out.println("[INFO] Test rows loaded: " + rows.size());
        }
        return rows;
    }
}