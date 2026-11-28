package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import com.testautomation.ui.pages.CartPage;
import com.testautomation.ui.pages.InventoryPage;
import com.testautomation.ui.support.UiTestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Cart")
class CartUiTest extends BaseUiTest {

    @Test
    @DisplayName("Two products added from the inventory show in the badge and in the cart")
    void addTwoProductsFromInventory() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart(UiTestData.BACKPACK)
                .addToCart(UiTestData.BIKE_LIGHT);

        assertThat(inventory.header().cartCount()).isEqualTo(2);

        CartPage cart = inventory.header().goToCart();

        assertThat(cart.itemNames()).containsExactlyInAnyOrder(UiTestData.BACKPACK, UiTestData.BIKE_LIGHT);
    }

    @Test
    @DisplayName("Removing a product on the cart page removes it from the list and decreases the badge")
    void removeProductOnCartPage() {
        CartPage cart = loginAsStandardUser()
                .addToCart(UiTestData.BACKPACK)
                .addToCart(UiTestData.BIKE_LIGHT)
                .header()
                .goToCart();
        assertThat(cart.header().cartCount()).isEqualTo(2);

        cart.removeItem(UiTestData.BACKPACK);

        assertThat(cart.itemNames()).containsExactly(UiTestData.BIKE_LIGHT);
        assertThat(cart.header().cartCount()).isEqualTo(1);
    }
}
