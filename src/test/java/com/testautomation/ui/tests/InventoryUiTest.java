package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Inventory")
class InventoryUiTest extends BaseUiTest {
    private static final int EXPECTED_PRODUCT_COUNT = 6;

    @Test
    @DisplayName("Inventory shows 6 products")
    void inventoryShowsSixProducts() {
        List<String> names = loginAsStandardUser().productNames();

        assertThat(names).hasSize(EXPECTED_PRODUCT_COUNT);
    }

    @Test
    @DisplayName("Sort Name (Z to A) lists names in descending alphabetical order")
    void sortByNameDescending() {
        List<String> names = loginAsStandardUser()
                .sortBy("za")
                .productNames();

        List<String> expected = names.stream().sorted(Comparator.reverseOrder()).toList();
        assertThat(names).hasSize(EXPECTED_PRODUCT_COUNT).isEqualTo(expected);
    }

    @Test
    @DisplayName("Sort Price (low to high) lists prices in ascending order")
    void sortByPriceAscending() {
        List<Double> prices = loginAsStandardUser()
                .sortBy("lohi")
                .productPrices();

        List<Double> expected = prices.stream().sorted().toList();
        assertThat(prices).hasSize(EXPECTED_PRODUCT_COUNT).isEqualTo(expected);
    }
}
