package com.qa.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartPage extends BasePage {
    private static final By ROWS = By.cssSelector("[data-test='inventory-item']");
    @FindBy(css = "[data-test='cart-list']")
    private WebElement list;
    @FindBy(css = "[data-test='shopping-cart-badge']")
    private WebElement badge;
    @FindBy(id = "checkout")
    private WebElement checkout;

    public CartPage() {
        PageFactory.initElements(driver, this);
    }

    public List<Product> items() {
        return wait.until(ExpectedConditions.visibilityOf(list)).findElements(ROWS)
                .stream().map(Product::from).toList();
    }

    public String badge() {
        return getText(badge);
    }

    public void remove(Product product) {
        WebElement row = wait.until(ExpectedConditions.visibilityOf(list)).findElements(ROWS).stream()
                .filter(candidate -> Product.from(candidate).equals(product)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Missing cart item: " + product.name()));
        click(row.findElement(By.cssSelector("button[data-test^='remove-']")));
    }

    public CheckoutPage checkout() {
        click(checkout);
        return new CheckoutPage();
    }
}
