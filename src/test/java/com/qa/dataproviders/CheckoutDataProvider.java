package com.qa.dataproviders;

import com.qa.utilities.ConfigReader;
import org.testng.annotations.DataProvider;

public class CheckoutDataProvider {
    @DataProvider
    public static Object[][] missingCheckoutFields() {
        String firstName = ConfigReader.getProperty("checkout.firstName");
        String lastName = ConfigReader.getProperty("checkout.lastName");
        String postalCode = ConfigReader.getProperty("checkout.postalCode");
        return new Object[][]{
            {"Missing first name", "", lastName, postalCode, "Error: First Name is required"},
            {"Missing last name", firstName, "", postalCode, "Error: Last Name is required"},
            {"Missing postal code", firstName, lastName, "", "Error: Postal Code is required"}
        };
    }
}
