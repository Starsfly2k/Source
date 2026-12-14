package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/** Khởi tạo Extent Report duy nhất cho cả lần chạy: target/extent-reports/ExtentReport.html */
public final class ExtentManager {
    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports get() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/ExtentReport.html");
            spark.config().setDocumentTitle("Course Hub Mini - Selenium Report");
            spark.config().setReportName("SOF309 - Selenium E2E (POM)");
            spark.config().setEncoding("UTF-8");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Browser", "Chrome (headless)");
            extent.setSystemInfo("App", "Course Hub Mini (Embedded Tomcat 10.1)");
        }
        return extent;
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
