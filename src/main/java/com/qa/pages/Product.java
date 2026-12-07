package com.qa.pages;

import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public record Product(String name, BigDecimal price) {
    static Product from(WebElement card) {
        return new Product(card.findElement(By.cssSelector("[data-test='inventory-item-name']")).getText(),
                dollars(card.findElement(By.cssSelector("[data-test='inventory-item-price']")).getText()));
    }

    static BigDecimal dollars(String label) {
        if (!label.matches("(?:.*: )?\\$[0-9]+\\.[0-9]{2}")) {
            throw new IllegalArgumentException("Expected a displayed USD amount, found: " + label);
        }
        return new BigDecimal(label.substring(label.indexOf('$') + 1));
    }
}
