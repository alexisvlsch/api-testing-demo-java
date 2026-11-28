package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import com.testautomation.ui.pages.InventoryPage;
import com.testautomation.ui.pages.ProductDetailsPage;
import com.testautomation.ui.support.UiTestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Product details")
class ProductDetailsUiTest extends BaseUiTest {

    @Test
    @DisplayName("Details page shows the same name and price as the inventory page")
    void detailsMatchInventory() {
        InventoryPage inventory = loginAsStandardUser();

        // Names and prices are read in the same display order, so the same index = the same product.
        List<String> names = inventory.productNames();
        List<Double> prices = inventory.productPrices();
        assertThat(names).contains(UiTestData.BACKPACK);
        double inventoryPrice = prices.get(names.indexOf(UiTestData.BACKPACK));

        ProductDetailsPage details = inventory.openProduct(UiTestData.BACKPACK);

        assertThat(details.name()).isEqualTo(UiTestData.BACKPACK);
        assertThat(details.price()).isEqualTo(inventoryPrice);
    }
}
