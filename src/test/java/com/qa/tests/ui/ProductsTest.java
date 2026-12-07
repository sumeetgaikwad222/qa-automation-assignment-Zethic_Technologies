package com.qa.tests.ui;

import com.qa.base.BaseClass;
import com.qa.pages.LoginPage;
import com.qa.pages.Product;
import com.qa.pages.ProductsPage;
import java.util.Comparator;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ProductsTest extends BaseClass {
    @Test
    public void everyCardHasNameAndPrice() {
        var items = new LoginPage().loginAsStandardUser().items();
        assertFalse(items.isEmpty(), "Expected products in the catalog");
        for (Product item : items) {
            assertFalse(item.name().isBlank(), "Product name must be present on its card");
            assertTrue(item.price().signum() >= 0, "Invalid price for " + item.name());
        }
    }

    @Test
    public void sortsByPriceAscending() {
        ProductsPage products = new LoginPage().loginAsStandardUser();
        var original = products.items();
        var expected = original.stream().map(Product::price).sorted().toList();
        products.sort("lohi");
        var sorted = products.items();
        assertEquals(sorted.stream().map(Product::price).toList(), expected, "Displayed price order");
        assertSameProducts(original, sorted);
    }

    @Test
    public void sortsByNameDescending() {
        ProductsPage products = new LoginPage().loginAsStandardUser();
        var original = products.items();
        var expected = original.stream().map(Product::name)
                .sorted(String.CASE_INSENSITIVE_ORDER.reversed()).toList();
        products.sort("za");
        var sorted = products.items();
        assertEquals(sorted.stream().map(Product::name).toList(), expected, "Displayed name order");
        assertSameProducts(original, sorted);
    }

    private void assertSameProducts(java.util.List<Product> original, java.util.List<Product> sorted) {
        Comparator<Product> byNameAndPrice = Comparator.comparing(Product::name).thenComparing(Product::price);
        assertEquals(sorted.stream().sorted(byNameAndPrice).toList(),
                original.stream().sorted(byNameAndPrice).toList(), "Product cards preserved after sorting");
    }
}
