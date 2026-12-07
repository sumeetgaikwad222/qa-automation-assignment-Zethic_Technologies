package com.qa.tests.ui;

import com.qa.base.BaseClass;
import com.qa.pages.LoginPage;
import com.qa.dataproviders.CheckoutDataProvider;
import com.qa.pages.CartPage;
import com.qa.pages.CheckoutPage;
import com.qa.pages.Product;
import com.qa.pages.ProductsPage;
import com.qa.utilities.ConfigReader;
import java.math.BigDecimal;
import java.util.List;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CheckoutTest extends BaseClass {
    @Test
    public void completesOrderWithCorrectTotals() {
        ProductsPage products = new LoginPage().loginAsStandardUser();
        List<Product> available = products.items().stream().distinct().toList();
        assertTrue(available.size() >= 2, "Need two distinct products");
        List<Product> selected = available.subList(0, 2);
        selected.forEach(products::add);

        CartPage cart = products.openCart();
        assertItems(cart.items(), selected, "Cart");
        CheckoutPage checkout = cart.checkout();
        checkout.submitInformation(ConfigReader.getProperty("checkout.firstName"), ConfigReader.getProperty("checkout.lastName"),
                ConfigReader.getProperty("checkout.postalCode"));
        assertItems(checkout.items(), selected, "Checkout overview");

        BigDecimal expectedSubtotal = selected.stream().map(Product::price).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal subtotal = checkout.subtotal();
        BigDecimal tax = checkout.tax();
        BigDecimal total = checkout.total();
        assertEquals(subtotal.compareTo(expectedSubtotal), 0,
                "Displayed subtotal " + subtotal + " should equal " + expectedSubtotal);
        assertEquals(total.compareTo(subtotal.add(tax)), 0,
                "Displayed total " + total + " should equal subtotal plus tax " + subtotal.add(tax));

        checkout.finish();
        assertEquals(checkout.confirmation(), "Thank you for your order!", "Order confirmation");
    }

    @Test(dataProvider = "missingCheckoutFields", dataProviderClass = CheckoutDataProvider.class)
    public void rejectsMissingInformation(String scenario, String first, String last, String postal, String expected) {
        ProductsPage products = new LoginPage().loginAsStandardUser();
        products.add(products.items().get(0));
        CheckoutPage checkout = products.openCart().checkout();
        checkout.submitInformation(first, last, postal);
        assertEquals(checkout.error(), expected, scenario);
    }

    private void assertItems(List<Product> actual, List<Product> expected, String page) {
        assertEquals(actual.size(), expected.size(), page + " row count");
        assertTrue(actual.containsAll(expected), page + " expected " + expected + "; actual " + actual);
    }
}
