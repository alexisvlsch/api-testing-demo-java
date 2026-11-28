package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import com.testautomation.ui.pages.CartPage;
import com.testautomation.ui.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.testautomation.config.Config;

import static org.assertj.core.api.Assertions.assertThat;

class PageObjectsSmokeUiTest extends BaseUiTest {

    @Test
    @DisplayName("Product added from its details page appears in the cart")
    void productAddedFromDetailsAppearsInCart() {
        CartPage cart = new LoginPage(getDriver())
                .loginAs(Config.getUiUsername(), Config.getUiPassword())
                .openProduct("Sauce Labs Backpack")
                .addToCart()
                .header()
                .goToCart();

        assertThat(cart.itemNames()).containsExactly("Sauce Labs Backpack");
    }
}