package com.qa.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class ProductsPage extends BasePage {
    private static final By CARDS = By.cssSelector("[data-test='inventory-item']");
    @FindBy(css = "[data-test='title']")
    private WebElement title;
    @FindBy(css = "[data-test='product-sort-container']")
    private WebElement sort;
    @FindBy(css = "[data-test='shopping-cart-link']")
    private WebElement cart;
    @FindBy(css = "[data-test='shopping-cart-badge']")
    private WebElement badge;

    public ProductsPage() {
        PageFactory.initElements(driver, this);
    }

    public String title() {
        return getText(title);
    }

    public List<Product> items() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(CARDS))
                .stream().map(Product::from).toList();
    }

    public void sort(String value) {
        new Select(wait.until(ExpectedConditions.elementToBeClickable(sort))).selectByValue(value);
    }

    public void add(Product product) {
        WebElement card = driver.findElements(CARDS).stream()
                .filter(candidate -> Product.from(candidate).equals(product)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Missing product: " + product.name()));
        click(card.findElement(By.cssSelector("button[data-test^='add-to-cart-']")));
    }

    public String badge() {
        return getText(badge);
    }

    public CartPage openCart() {
        click(cart);
        return new CartPage();
    }
}
