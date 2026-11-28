package com.testautomation.tests;

import com.testautomation.config.Config;
import com.testautomation.helpers.ApiResponseParser;
import com.testautomation.pojos.ApiResponse;
import com.testautomation.pojos.ErrorData;
import com.testautomation.pojos.auth.LoginData;
import com.testautomation.pojos.auth.LoginRequest;
import com.testautomation.pojos.auth.UserDetails;
import com.testautomation.pojos.cart.AddCartItemRequest;
import com.testautomation.pojos.cart.AddedCartItem;
import com.testautomation.pojos.cart.Cart;
import com.testautomation.pojos.cart.UpdateCartItemRequest;
import com.testautomation.pojos.cart.UpdatedCartItem;
import com.testautomation.services.AuthService;
import com.testautomation.services.CartService;
import com.testautomation.utils.TestLoggingExtension;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.testautomation.helpers.RequestSpecFactory.notFoundJson;
import static com.testautomation.helpers.RequestSpecFactory.okJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@Tag("api")
@ExtendWith(TestLoggingExtension.class)
class AuthAndCartApiTest {

    // user2 is reserved for this class: no shared cart state with other classes in parallel runs
    private static final String CART_USER_ID = "user2";
    private static final String LOGIN_USER_ID = "user1";      // owner of the configured credentials
    private static final String UNKNOWN_USER_ID = "user4";
    private static final String LAPTOP_ID = "laptop1";
    private static final String LAPTOP_NAME = "Gaming Laptop";
    private static final double LAPTOP_PRICE = 1299.99;
    private static final double PRICE_TOLERANCE = 0.01;

    // JUnit creates a new instance per test method, so these are never shared between tests
    private final AuthService authService = new AuthService();
    private final CartService cartService = new CartService();
    private final List<String> createdItemIds = new ArrayList<>();

    @AfterEach
    void removeCreatedCartItems() {
        // Runs even if the test failed
        for (String itemId : createdItemIds) {
            cartService.removeItem(CART_USER_ID, itemId);
        }
    }

    // ---------- positive ----------

    @Test
    @DisplayName("Login with valid credentials returns LOGIN_SUCCESS and the user's identity")
    void login_with_valid_credentials_succeeds() {
        Response res = authService.login(credentials(Config.getApiPassword()));

        res.then().spec(okJson());
        ApiResponse<LoginData> body = ApiResponseParser.parse(res, LoginData.class);
        assertThat(body.getCode()).isEqualTo("LOGIN_SUCCESS");
        assertThat(body.getData().getUserId()).isEqualTo(LOGIN_USER_ID);
        assertThat(body.getData().getUsername()).isEqualTo(Config.getApiUsername());
    }

    @Test
    @DisplayName("Get user2 returns jane_smith with a purchase limit of 3000")
    void get_existing_user_returns_user_details() {
        Response res = authService.getUser(CART_USER_ID);

        res.then().spec(okJson());
        UserDetails user = ApiResponseParser.parse(res, UserDetails.class).getData();
        assertThat(user.getUsername()).isEqualTo("jane_smith");
        assertThat(user.getPurchaseLimit()).isCloseTo(3000.0, within(PRICE_TOLERANCE));
    }

    @Test
    @DisplayName("Get cart of user2 returns the user's cart with an items list")
    void get_cart_returns_cart_of_user() {
        Response res = cartService.getCart(CART_USER_ID);

        res.then().spec(okJson());
        Cart cart = ApiResponseParser.parse(res, Cart.class).getData();
        assertThat(cart.getUserId()).isEqualTo(CART_USER_ID);
        assertThat(cart.getItems()).isNotNull();
    }

    @Test
    @DisplayName("Add 1 laptop to the cart returns the new item with product name and unit price")
    void add_item_to_cart_returns_created_item() {
        AddedCartItem item = addToCart(LAPTOP_ID, 1);

        assertThat(item.getItemId()).isNotBlank();
        assertThat(item.getProductName()).isEqualTo(LAPTOP_NAME);
        assertThat(item.getUnitPrice()).isCloseTo(LAPTOP_PRICE, within(PRICE_TOLERANCE));
    }

    @Test
    @DisplayName("Update item quantity to 3 returns newQuantity 3 and totalPrice = 3 x unitPrice")
    void update_item_quantity_recalculates_total_price() {
        AddedCartItem item = addToCart(LAPTOP_ID, 1);

        Response res = cartService.updateItem(CART_USER_ID, item.getItemId(),
                new UpdateCartItemRequest().setQuantity(3));

        res.then().spec(okJson());
        UpdatedCartItem updated = ApiResponseParser.parse(res, UpdatedCartItem.class).getData();
        assertThat(updated.getNewQuantity()).isEqualTo(3);
        assertThat(updated.getTotalPrice()).isCloseTo(3 * item.getUnitPrice(), within(PRICE_TOLERANCE));
    }

    // ---------- negative ----------

    @Test
    @DisplayName("Login with a wrong password is rejected with 401 LOGIN_FAILED and no data")
    void login_with_wrong_password_is_rejected() {
        Response res = authService.login(credentials(Config.getApiPassword() + "-wrong"));

        res.then().statusCode(401);
        ApiResponse<ErrorData> body = ApiResponseParser.parse(res, ErrorData.class);
        assertThat(body.getSuccess()).isFalse();
        assertThat(body.getCode()).isEqualTo("LOGIN_FAILED");
        assertThat(body.getData()).isNull();
    }

    @Test
    @DisplayName("Get an unknown user returns 404 USER_NOT_FOUND")
    void get_unknown_user_returns_not_found() {
        Response res = authService.getUser(UNKNOWN_USER_ID);

        res.then().spec(notFoundJson());
        assertThat(ApiResponseParser.parse(res, ErrorData.class).getCode()).isEqualTo("USER_NOT_FOUND");
    }

    @Test
    @DisplayName("Add an unknown product to the cart returns 404 PRODUCT_NOT_FOUND with that productId")
    void add_unknown_product_returns_not_found() {
        Response res = cartService.addItem(CART_USER_ID,
                new AddCartItemRequest().setProductId("doesNotExist").setQuantity(1));

        res.then().spec(notFoundJson());
        ApiResponse<ErrorData> body = ApiResponseParser.parse(res, ErrorData.class);
        assertThat(body.getCode()).isEqualTo("PRODUCT_NOT_FOUND");
        assertThat(body.getData().getProductId()).isEqualTo("doesNotExist");
    }

    @Test
    @DisplayName("Update an unknown cart item returns 404 CART_ITEM_NOT_FOUND")
    void update_unknown_item_returns_not_found() {
        String unknownItemId = UUID.randomUUID().toString();

        Response res = cartService.updateItem(CART_USER_ID, unknownItemId,
                new UpdateCartItemRequest().setQuantity(1));

        res.then().spec(notFoundJson());
        assertThat(ApiResponseParser.parse(res, ErrorData.class).getCode()).isEqualTo("CART_ITEM_NOT_FOUND");
    }

    // ---------- helpers ----------

    private LoginRequest credentials(String password) {
        return new LoginRequest().setUsername(Config.getApiUsername()).setPassword(password);
    }

    /** Adds a product to user2's cart and registers the item for cleanup in @AfterEach. */
    private AddedCartItem addToCart(String productId, int quantity) {
        Response res = cartService.addItem(CART_USER_ID,
                new AddCartItemRequest().setProductId(productId).setQuantity(quantity));

        res.then().spec(okJson());
        AddedCartItem item = ApiResponseParser.parse(res, AddedCartItem.class).getData();
        if (item != null && item.getItemId() != null) {
            createdItemIds.add(item.getItemId());   // registered before any field assertion
        }
        return item;
    }
}