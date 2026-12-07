package com.qa.pages;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CheckoutPage extends BasePage {
    @FindBy(id = "first-name")
    private WebElement first;
    @FindBy(id = "last-name")
    private WebElement last;
    @FindBy(id = "postal-code")
    private WebElement postal;
    @FindBy(id = "continue")
    private WebElement next;
    @FindBy(css = "[data-test='error']")
    private WebElement error;
    @FindBy(css = "[data-test='subtotal-label']")
    private WebElement subtotal;
    @FindBy(css = "[data-test='tax-label']")
    private WebElement tax;
    @FindBy(css = "[data-test='total-label']")
    private WebElement total;
    @FindBy(id = "finish")
    private WebElement finish;
    @FindBy(css = "[data-test='complete-header']")
    private WebElement confirmation;

    public CheckoutPage() {
        PageFactory.initElements(driver, this);
    }

    public void submitInformation(String firstName, String lastName, String postalCode) {
        sendKeys(first, firstName);
        sendKeys(last, lastName);
        sendKeys(postal, postalCode);
        click(next);
    }

    public String error() {
        return getText(error);
    }

    public List<Product> items() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        By.cssSelector("[data-test='inventory-item']")))
                .stream().map(Product::from).toList();
    }

    public BigDecimal subtotal() {
        return Product.dollars(getText(subtotal));
    }

    public BigDecimal tax() {
        return Product.dollars(getText(tax));
    }

    public BigDecimal total() {
        return Product.dollars(getText(total));
    }

    public void finish() {
        click(finish);
    }

    public String confirmation() {
        return getText(confirmation);
    }
}
