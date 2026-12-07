package com.qa.tests.ui;

import com.qa.base.BaseClass;
import com.qa.pages.LoginPage;
import com.qa.pages.CartPage;
import com.qa.pages.Product;
import com.qa.pages.ProductsPage;
import java.util.List;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CartTest extends BaseClass {
    @Test
    public void addsTwoProductsAndRemovesOne() {
        ProductsPage products = new LoginPage().loginAsStandardUser();
        List<Product> available = products.items().stream().distinct().toList();
        assertTrue(available.size() >= 2, "Need two distinct products");
        List<Product> selected = available.subList(0, 2);
        selected.forEach(products::add);
        assertEquals(products.badge(), "2", "Badge with two items");
        CartPage cart = products.openCart();
        var actual = cart.items();
        assertEquals(actual.size(), 2, "Cart row count");
        assertTrue(actual.containsAll(selected), "Cart names and prices should match " + selected + "; actual " + actual);

        cart.remove(selected.get(0));
        assertEquals(cart.badge(), "1", "Badge after removal");
        var remaining = cart.items();
        assertFalse(remaining.contains(selected.get(0)), "Removed item still in the cart");
        assertEquals(remaining, List.of(selected.get(1)), "Remaining item and price");
    }
}
