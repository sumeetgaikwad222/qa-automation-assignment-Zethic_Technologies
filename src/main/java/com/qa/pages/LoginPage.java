package com.qa.pages;

import com.qa.utilities.ConfigReader;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage extends BasePage {
    @FindBy(className = "login_logo")
    private WebElement logo;
    @FindBy(id = "user-name")
    private WebElement username;
    @FindBy(id = "password")
    private WebElement password;
    @FindBy(id = "login-button")
    private WebElement submit;
    @FindBy(css = "[data-test='error']")
    private WebElement error;

    public LoginPage() {
        PageFactory.initElements(driver, this);
    }

    public String logo() {
        return getText(logo);
    }

    public void login(String user, String secret) {
        enterUsername(user);
        enterPassword(secret);
        clickLogin();
    }

    public void enterUsername(String user) {
        sendKeys(username, user);
    }

    public void enterPassword(String secret) {
        sendKeys(password, secret);
    }

    public void clickLogin() {
        click(submit);
    }

    public ProductsPage loginAsStandardUser() {
        login(ConfigReader.getProperty("ui.standard"), ConfigReader.getProperty("ui.password"));
        return new ProductsPage();
    }

    public String error() {
        return getText(error);
    }
}
