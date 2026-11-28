package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import com.testautomation.ui.pages.CartPage;
import com.testautomation.ui.pages.CheckoutCompletePage;
import com.testautomation.ui.pages.CheckoutOverviewPage;
import com.testautomation.ui.pages.InventoryPage;
import com.testautomation.ui.pages.ProductDetailsPage;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.testautomation.ui.support.UiTestData.BACKPACK;
import static com.testautomation.ui.support.UiTestData.BIKE_LIGHT;
import static com.testautomation.ui.support.UiTestData.FIRST_NAME;
import static com.testautomation.ui.support.UiTestData.LAST_NAME;
import static com.testautomation.ui.support.UiTestData.POSTAL_CODE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@DisplayName("Checkout end-to-end")
class CheckoutE2EUiTest extends BaseUiTest {
    private static final double TAX_RATE  = 0.08;
    private static final double TOLERANCE = 0.01;

    @Test
    @DisplayName("Buying two products: overview totals are correct and the order is confirmed")
    void buyTwoProducts() {
        InventoryPage inventory = Allure.step("Log in as standard user", () -> loginAsStandardUser());

        double expectedItemTotal = Allure.step("Read both prices on the inventory page",
                () -> priceOf(inventory, BACKPACK) + priceOf(inventory, BIKE_LIGHT));

        CartPage cart = Allure.step("Add Backpack and Bike Light, open the cart", () -> {
            CartPage page = inventory.addToCart(BACKPACK).addToCart(BIKE_LIGHT).header().goToCart();
            assertThat(page.itemNames()).containsExactlyInAnyOrder(BACKPACK, BIKE_LIGHT);
            return page;
        });

        CheckoutOverviewPage overview = Allure.step("Fill in the checkout information",
                () -> cart.checkout()
                        .fillInformation(FIRST_NAME, LAST_NAME, POSTAL_CODE)
                        .continueToOverview());

        Allure.step("Check the overview items and totals", () -> {
            assertThat(overview.itemNames()).containsExactlyInAnyOrder(BACKPACK, BIKE_LIGHT);
            double itemTotal = overview.itemTotal();
            double tax = overview.tax();
            assertThat(itemTotal).isCloseTo(expectedItemTotal, within(TOLERANCE));
            assertThat(tax).isCloseTo(itemTotal * TAX_RATE, within(TOLERANCE));
            assertThat(overview.total()).isCloseTo(itemTotal + tax, within(TOLERANCE));
        });

        CheckoutCompletePage complete = Allure.step("Finish the order", () -> overview.finish());

        Allure.step("Check the confirmation and that the cart badge is gone", () -> {
            assertThat(complete.completeHeaderText()).isEqualTo("Thank you for your order!");
            assertThat(complete.header().cartCount()).isZero();
        });
    }

    @Test
    @DisplayName("Cheapest product added from its details page can be removed from the cart")
    void addCheapestFromDetailsThenRemoveIt() {
        InventoryPage inventory = Allure.step("Log in and sort by price (low to high)",
                () -> loginAsStandardUser().sortBy("lohi"));

        String cheapest = Allure.step("Pick the cheapest product (first after sorting)",
                () -> inventory.productNames().get(0));

        InventoryPage backOnInventory = Allure.step("Add it to the cart from its details page", () -> {
            ProductDetailsPage details = inventory.openProduct(cheapest).addToCart();
            assertThat(details.header().cartCount()).isEqualTo(1);
            return details.backToProducts();
        });

        CartPage cart = Allure.step("Open the cart and remove the product", () -> {
            CartPage page = backOnInventory.header().goToCart();
            assertThat(page.itemNames()).containsExactly(cheapest);
            return page.removeItem(cheapest);
        });

        Allure.step("Check the cart is empty and the badge is gone", () -> {
            assertThat(cart.itemNames()).isEmpty();
            assertThat(cart.header().cartCount()).isZero();
        });

        Allure.step("Continue shopping goes back to the inventory", () -> {
            assertThat(cart.continueShopping().title()).isEqualTo("Products");
        });
    }

    // Names and prices are read in the same display order, so the same index = the same product.
    private static double priceOf(InventoryPage inventory, String productName) {
        List<String> names = inventory.productNames();
        assertThat(names).contains(productName);
        return inventory.productPrices().get(names.indexOf(productName));
    }
}
