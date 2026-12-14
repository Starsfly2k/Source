package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.demo.AppServer;
import com.demo.selenium.pages.CoursePage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.utils.ExtentManager;
import com.demo.selenium.utils.ScreenshotUtil;
import org.apache.catalina.startup.Tomcat;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

/**
 * Lớp cơ sở cho các test Selenium (TestNG):
 *  - Tự khởi động AppServer (Embedded Tomcat) nếu chưa có server chạy ở baseUrl.
 *  - Tạo ChromeDriver mới cho mỗi test (headless mặc định) => các test độc lập nhau.
 *  - Ghi Extent Report + chụp screenshot (ở các bước quan trọng và khi test fail).
 *
 * Tham số chạy: -DbaseUrl=http://localhost:8080  -Dheadless=false (xem trình duyệt khi chạy local)
 */
public abstract class BaseSeleniumTest {
    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");

    private static Tomcat embeddedServer;
    private static boolean serverStartedByTests;

    protected WebDriver driver;
    protected ExtentTest report;

    @BeforeSuite(alwaysRun = true)
    public synchronized void startServerIfNeeded() throws Exception {
        if (isServerUp()) {
            return;
        }
        int port = URI.create(BASE_URL).getPort() > 0 ? URI.create(BASE_URL).getPort() : 8080;
        embeddedServer = AppServer.createAndStart(port);
        serverStartedByTests = true;
    }

    @AfterSuite(alwaysRun = true)
    public synchronized void stopServerAndFlushReport() throws Exception {
        ExtentManager.flush();
        if (serverStartedByTests && embeddedServer != null) {
            embeddedServer.stop();
            embeddedServer.destroy();
            embeddedServer = null;
            serverStartedByTests = false;
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver(Method method) {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equalsIgnoreCase(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1366,900",
                "--remote-allow-origins=*", "--lang=vi");
        driver = new ChromeDriver(options);

        org.testng.annotations.Test meta = method.getAnnotation(org.testng.annotations.Test.class);
        String title = (meta != null && !meta.description().isEmpty()) ? meta.description() : method.getName();
        report = ExtentManager.get().createTest(title);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver(ITestResult result) {
        try {
            if (driver != null) {
                if (result.getStatus() == ITestResult.FAILURE) {
                    String shot = ScreenshotUtil.capture(driver, "FAIL_" + result.getMethod().getMethodName());
                    attach(Status.FAIL, "Test thất bại: " + result.getThrowable(), shot);
                } else if (result.getStatus() == ITestResult.SUCCESS) {
                    report.log(Status.PASS, "Test đạt");
                } else if (result.getStatus() == ITestResult.SKIP) {
                    report.log(Status.SKIP, "Test bị bỏ qua");
                }
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    // ---------- Helper dùng chung ----------

    /** Ghi một bước vào Extent Report kèm ảnh chụp màn hình. */
    protected void step(String message) {
        String shot = ScreenshotUtil.capture(driver, message);
        attach(Status.INFO, message, shot);
    }

    protected CoursePage loginAsAdmin() {
        return new LoginPage(driver, BASE_URL).open().loginAs("admin", "Admin123");
    }

    private void attach(Status status, String message, String shotFileName) {
        try {
            if (shotFileName != null) {
                // Báo cáo ở target/extent-reports/, ảnh ở target/screenshots/
                report.log(status, message,
                        MediaEntityBuilder.createScreenCaptureFromPath("../screenshots/" + shotFileName).build());
                return;
            }
        } catch (Exception ignored) {
            // rơi xuống ghi log không kèm ảnh
        }
        report.log(status, message);
    }

    private static boolean isServerUp() {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/login").openConnection();
            c.setConnectTimeout(1500);
            c.setReadTimeout(1500);
            return c.getResponseCode() < 500;
        } catch (Exception e) {
            return false;
        }
    }
}
