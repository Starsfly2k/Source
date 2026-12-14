package com.demo.selenium.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/** Chụp ảnh màn hình và lưu vào target/screenshots/ (được upload làm Artifact trên CI). */
public final class ScreenshotUtil {
    public static final Path DIR = Paths.get("target", "screenshots");

    private ScreenshotUtil() {
    }

    /** @return tên file ảnh (không gồm thư mục), hoặc null nếu chụp lỗi. */
    public static String capture(WebDriver driver, String name) {
        try {
            Files.createDirectories(DIR);
            String fileName = name.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + System.currentTimeMillis() + ".png";
            Path src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(src, DIR.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException | RuntimeException e) {
            System.err.println("Không chụp được screenshot: " + e.getMessage());
            return null;
        }
    }
}
