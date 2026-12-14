package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Page Object cho /courses (courses.jsp): form thêm/sửa, tìm kiếm, bảng khóa học. */
public class CoursePage extends BasePage {
    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By courseIdHidden = By.id("course-id");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By tuitionInput = By.id("tuition");
    private final By slotsInput = By.id("slots");
    private final By levelInput = By.id("level");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");
    private final By tableRows = By.cssSelector("#course-table tbody tr");

    public CoursePage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public CoursePage open() {
        driver.get(baseUrl + "/courses");
        return this;
    }

    // ---------- Trạng thái trang ----------

    public boolean isLoaded() {
        return waitPresent(welcomeUser);
    }

    public String getWelcomeText() {
        return textOf(welcomeUser);
    }

    public boolean isErrorDisplayed() {
        return waitPresent(errorMsg);
    }

    public String getErrorMessage() {
        return textOf(errorMsg);
    }

    public boolean isSuccessDisplayed() {
        return waitPresent(successMsg);
    }

    public String getSuccessMessage() {
        return textOf(successMsg);
    }

    // ---------- Form thêm / sửa ----------

    public CoursePage fillForm(String code, String name, String tuition, String slots, String level) {
        type(codeInput, code);
        type(nameInput, name);
        type(tuitionInput, tuition);
        type(slotsInput, slots);
        type(levelInput, level);
        return this;
    }

    public CoursePage clickSave() {
        click(saveButton);
        return this;
    }

    /** Thêm mới một khóa học (điền form + bấm "Lưu khóa học"). */
    public CoursePage addCourse(String code, String name, String tuition, String slots, String level) {
        return fillForm(code, name, tuition, slots, level).clickSave();
    }

    /** Bấm nút "Sửa" của dòng có mã khóa học tương ứng -> form được điền sẵn (gồm #course-id). */
    public CoursePage clickEdit(String code) {
        WebElement editBtn = rowByCode(code).findElement(By.cssSelector("button.btn-edit"));
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
        return this;
    }

    /** Sửa tên của một khóa học có sẵn và lưu lại. */
    public CoursePage editCourseName(String code, String newName) {
        clickEdit(code);
        type(nameInput, newName);
        return clickSave();
    }

    public String getCourseIdFieldValue() {
        return driver.findElement(courseIdHidden).getAttribute("value");
    }

    public String getCodeFieldValue() {
        return visible(codeInput).getAttribute("value");
    }

    public String getNameFieldValue() {
        return visible(nameInput).getAttribute("value");
    }

    // ---------- Xóa / tìm kiếm ----------

    public CoursePage deleteCourse(String code) {
        WebElement deleteBtn = rowByCode(code).findElement(By.cssSelector("button.btn-danger"));
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
        return this;
    }

    public CoursePage search(String keyword) {
        type(searchInput, keyword);
        click(searchButton);
        wait.until(ExpectedConditions.urlContains("keyword="));
        return this;
    }

    // ---------- Bảng dữ liệu ----------

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean hasCourse(String code) {
        return !driver.findElements(rowLocator(code)).isEmpty();
    }

    /** Lấy ID (cột đầu tiên) của dòng có mã khóa học tương ứng. */
    public String getCourseId(String code) {
        return rowByCode(code).findElements(By.tagName("td")).get(0).getText().trim();
    }

    public String getCourseName(String code) {
        return rowByCode(code).findElements(By.tagName("td")).get(2).getText().trim();
    }

    public List<WebElement> getAllRows() {
        return driver.findElements(tableRows);
    }

    // ---------- Đăng xuất ----------

    public LoginPage logout() {
        click(logoutButton);
        wait.until(ExpectedConditions.urlContains("/login"));
        return new LoginPage(driver, baseUrl);
    }

    private By rowLocator(String code) {
        return By.cssSelector("#course-table tbody tr[data-course-code='" + code + "']");
    }

    private WebElement rowByCode(String code) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator(code)));
    }
}
