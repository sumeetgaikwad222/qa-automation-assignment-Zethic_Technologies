package com.qa.tests.ui;

import com.qa.base.BaseClass;
import com.qa.pages.LoginPage;
import com.qa.pages.ProductsPage;
import com.qa.utilities.ConfigReader;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class LoginTest extends BaseClass {
    @Test
    public void loginPageLoads() {
        assertEquals(new LoginPage().logo(), "Swag Labs", "Login logo");
    }

    @Test
    public void validLoginOpensProducts() {
        ProductsPage productsPage = new LoginPage().loginAsStandardUser();
        assertEquals(productsPage.title(), "Products", "Page heading after valid login");
    }

    @Test
    public void lockedUserSeesError() {
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.getProperty("ui.locked"), ConfigReader.getProperty("ui.password"));
        assertEquals(loginPage.error(), "Epic sadface: Sorry, this user has been locked out.");
    }

    @Test
    public void wrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.getProperty("ui.standard"), ConfigReader.getProperty("ui.invalidPassword"));
        assertEquals(loginPage.error(), "Epic sadface: Username and password do not match any user in this service");
    }

    @Test
    public void emptyUsernameShowsError() {
        LoginPage loginPage = new LoginPage();
        loginPage.login("", ConfigReader.getProperty("ui.password"));
        assertEquals(loginPage.error(), "Epic sadface: Username is required");
    }
}
