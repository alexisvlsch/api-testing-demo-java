package com.testautomation.ui.support;

import java.util.Locale;

/** Small text rules for products, shared by several pages. */
public final class Products {

    private Products() {
    }

    /** "Sauce Labs Bolt T-Shirt" -> "sauce-labs-bolt-t-shirt" (suffix of the add/remove buttons' data-test). */
    public static String slug(String productName) {
        return productName.toLowerCase(Locale.ROOT).replace(' ', '-');
    }

    /** "$29.99" -> 29.99 */
    public static double parsePrice(String text) {
        return Double.parseDouble(text.replace("$", "").trim());
    }
}