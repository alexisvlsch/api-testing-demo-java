package com.testautomation.tests;

import com.testautomation.helpers.ApiResponseParser;
import com.testautomation.pojos.ApiResponse;
import com.testautomation.pojos.ErrorData;
import com.testautomation.pojos.cart.AddedCartItem;
import com.testautomation.pojos.cart.Cart;
import com.testautomation.pojos.cart.CartItem;
import com.testautomation.pojos.cart.RemovedCartItem;
import com.testautomation.pojos.cart.UpdatedCartItem;
import com.testautomation.services.CartService;
import com.testautomation.utils.TestLoggingExtension;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static com.testautomation.helpers.RequestSpecFactory.notFoundJson;
import static com.testautomation.helpers.RequestSpecFactory.okJson;
import static com.testautomation.helpers.TestDataFactory.addItemRequest;
import static com.testautomation.helpers.TestDataFactory.updateItemRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@Tag("api")
@ExtendWith(TestLoggingExtension.class)
class CartItemCrudApiTest {

    // user1 is reserved for this class: no shared cart state with other classes in parallel runs
    private static final String USER_ID = "user1";
    private static final String LAPTOP_ID = "laptop1";
    private static final double PRICE_TOLERANCE = 0.01;

    private final CartService cartService = new CartService();

    // Set as soon as the item exists, cleared once the test has deleted it itself
    private String itemIdToCleanUp;

    @AfterEach
    void removeItemIfStillInCart() {
        if (itemIdToCleanUp != null) {
            cartService.removeItem(USER_ID, itemIdToCleanUp);
        }
    }

    @Test
    @DisplayName("Cart item CRUD: create, read, update, read, delete, read, delete again -> 404")
    void cart_item_full_crud_lifecycle() {
        AddedCartItem created = Allure.step("1. Create: add laptop1 x2", () -> {
            Response res = cartService.addItem(USER_ID, addItemRequest(LAPTOP_ID, 2));
            res.then().spec(okJson());
            AddedCartItem item = ApiResponseParser.parse(res, AddedCartItem.class).getData();
            itemIdToCleanUp = item.getItemId();   // registered before the field assertions
            assertThat(item.getItemId()).isNotBlank();
            assertThat(item.getQuantity()).isEqualTo(2);
            return item;
        });
        String itemId = created.getItemId();
        double unitPrice = created.getUnitPrice();

        Allure.step("2. Read: item is in the cart with quantity 2", () -> {
            assertItemInCart(itemId, 2, unitPrice);
        });

        Allure.step("3. Update: set quantity to 5", () -> {
            Response res = cartService.updateItem(USER_ID, itemId, updateItemRequest(5));
            res.then().spec(okJson());
            UpdatedCartItem updated = ApiResponseParser.parse(res, UpdatedCartItem.class).getData();
            assertThat(updated.getNewQuantity()).isEqualTo(5);
        });

        Allure.step("4. Read: same item now has quantity 5", () -> {
            assertItemInCart(itemId, 5, unitPrice);
        });

        Allure.step("5. Delete: remove the item", () -> {
            Response res = cartService.removeItem(USER_ID, itemId);
            res.then().spec(okJson());
            itemIdToCleanUp = null;               // already gone, nothing left to clean up
            RemovedCartItem removed = ApiResponseParser.parse(res, RemovedCartItem.class).getData();
            assertThat(removed.getItemId()).isEqualTo(itemId);
        });

        Allure.step("6. Read: item is no longer in the cart", () -> {
            assertThat(getCart().getItems())
                    .extracting(CartItem::getItemId)
                    .doesNotContain(itemId);
        });

        Allure.step("7. Delete again: 404 CART_ITEM_NOT_FOUND", () -> {
            Response res = cartService.removeItem(USER_ID, itemId);
            res.then().spec(notFoundJson());
            ApiResponse<ErrorData> body = ApiResponseParser.parse(res, ErrorData.class);
            assertThat(body.getCode()).isEqualTo("CART_ITEM_NOT_FOUND");
        });
    }

    // ---------- helpers ----------

    private Cart getCart() {
        Response res = cartService.getCart(USER_ID);
        res.then().spec(okJson());
        return ApiResponseParser.parse(res, Cart.class).getData();
    }

    private void assertItemInCart(String itemId, int expectedQuantity, double unitPrice) {
        CartItem item = getCart().getItems().stream()
                .filter(i -> itemId.equals(i.getItemId()))
                .findFirst()
                .orElse(null);

        assertThat(item).as("item %s in cart of %s", itemId, USER_ID).isNotNull();
        assertThat(item.getProductId()).isEqualTo(LAPTOP_ID);
        assertThat(item.getQuantity()).isEqualTo(expectedQuantity);
        assertThat(item.getTotalPrice()).isCloseTo(expectedQuantity * unitPrice, within(PRICE_TOLERANCE));
    }
}