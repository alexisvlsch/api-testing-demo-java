package com.testautomation.tests;

import com.testautomation.helpers.ApiResponseParser;
import com.testautomation.pojos.ApiResponse;
import com.testautomation.pojos.auth.UserDetails;
import com.testautomation.pojos.cart.AddedCartItem;
import com.testautomation.pojos.cart.Cart;
import com.testautomation.pojos.order.Order;
import com.testautomation.pojos.payment.Payment;
import com.testautomation.pojos.payment.PaymentAmountMismatch;
import com.testautomation.services.AuthService;
import com.testautomation.services.CartService;
import com.testautomation.services.OrderService;
import com.testautomation.services.PaymentService;
import com.testautomation.utils.TestLoggingExtension;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.google.gson.Gson;
import com.testautomation.pojos.Product;
import com.testautomation.services.ProductService;
import static com.testautomation.helpers.RequestSpecFactory.okJson;
import static com.testautomation.helpers.TestDataFactory.addItemRequest;
import static com.testautomation.helpers.TestDataFactory.createOrderRequest;
import static com.testautomation.helpers.TestDataFactory.paymentRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Tag("api")
@ExtendWith(TestLoggingExtension.class)
class CheckoutE2EApiTest {

    // user3 is reserved for this class: its cart, orders and spending are touched only here
    private static final String USER_ID = "user3";
    private static final String LAPTOP_ID = "laptop1";
    private static final double TAX_RATE = 0.08;
    private static final double TOLERANCE = 0.01;

    private final AuthService authService = new AuthService();
    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();
    private final PaymentService paymentService = new PaymentService();
    private final ProductService productService = new ProductService();

    // Cart item added by the test; cleared once the API itself has emptied the cart
    private String itemIdToCleanUp;

    private static final Logger log = LoggerFactory.getLogger(CheckoutE2EApiTest.class);
    private static final int MAX_PAYMENT_ATTEMPTS = 3;

    @AfterEach
    void removeCartItemIfStillThere() {
        if (itemIdToCleanUp != null) {
            cartService.removeItem(USER_ID, itemIdToCleanUp);   // 404 if already gone: ignored
        }
    }

    @Test
    @DisplayName("Checkout and pay: cart -> order -> payment -> order PAID, cart emptied, spending updated")
    void checkout_and_pay_happy_path() {
        double spentBefore = Allure.step("1. Read user3: remember currentSpent", () -> {
            return getUser().getCurrentSpent();
        });

        int stockBefore = availableStock(LAPTOP_ID);

        AddedCartItem item = Allure.step("2. Add laptop1 x1 to the cart", () -> {
            AddedCartItem added = addLaptopToCart();
            assertThat(added.getItemId()).isNotBlank();
            return added;
        });

        double cartTotal = Allure.step("3. Calculate: subtotal, 8% tax, total", () -> {
            Cart cart = calculateCart();
            assertThat(cart.getSubtotal()).isCloseTo(item.getUnitPrice(), within(TOLERANCE));
            assertThat(cart.getTax()).isCloseTo(cart.getSubtotal() * TAX_RATE, within(TOLERANCE));
            assertThat(cart.getTotal()).isCloseTo(cart.getSubtotal() + cart.getTax(), within(TOLERANCE));
            return cart.getTotal();
        });

        Order created = Allure.step("4. Create order: CREATED with the cart total", () -> {
            Order order = createOrder();
            assertThat(order.getOrderId()).isNotBlank();
            assertThat(order.getStatus()).isEqualTo("CREATED");
            assertThat(order.getTotal()).isCloseTo(cartTotal, within(TOLERANCE));
            return order;
        });
        String orderId = created.getOrderId();
        double orderTotal = created.getTotal();

        Allure.step("5. Get order: user3, 1 laptop, not paid yet", () -> {
            Order order = getOrder(orderId);
            assertThat(order.getUserId()).isEqualTo(USER_ID);
            assertThat(order.getItems()).hasSize(1);
            assertThat(order.getItems().get(0).getProductId()).isEqualTo(LAPTOP_ID);
            assertThat(order.getPaymentId()).isNull();
        });

        Payment payment = Allure.step("6. Pay the exact order total", () -> {
            Response res = payWithRetry(orderId, orderTotal);
            res.then().spec(okJson());
            Payment paid = ApiResponseParser.parse(res, Payment.class).getData();
            assertThat(paid.getStatus()).isEqualTo("SUCCESS");
            assertThat(paid.getPaymentId()).isNotBlank();
            return paid;
        });
        String paymentId = payment.getPaymentId();

        Allure.step("7. Get payment status: SUCCESS for this order and amount", () -> {
            Response res = paymentService.getPaymentStatus(paymentId);
            res.then().spec(okJson());
            Payment status = ApiResponseParser.parse(res, Payment.class).getData();
            assertThat(status.getStatus()).isEqualTo("SUCCESS");
            assertThat(status.getAmount()).isCloseTo(orderTotal, within(TOLERANCE));
            assertThat(status.getOrderId()).isEqualTo(orderId);
        });

        Allure.step("8. Get order again: PAID with the payment id", () -> {
            Order order = getOrder(orderId);
            assertThat(order.getStatus()).isEqualTo("PAID");
            assertThat(order.getPaymentId()).isEqualTo(paymentId);
        });


        Allure.step("9. Get cart: emptied by the payment", () -> {
            assertThat(getCart().getItems()).isEmpty();
            itemIdToCleanUp = null;   // the API removed it, nothing left to clean up
        });

        Allure.step("10. Read user3: currentSpent increased by the order total", () -> {
            assertThat(getUser().getCurrentSpent()).isCloseTo(spentBefore + orderTotal, within(TOLERANCE));
        });

        Allure.step("11. Stock of laptop1 decreased by 1", () -> {
            assertThat(availableStock(LAPTOP_ID)).isEqualTo(stockBefore - 1);
        });
    }

    @Test
    @DisplayName("Paying an order with a wrong amount is rejected with 400 PAYMENT_AMOUNT_MISMATCH")
    void pay_with_wrong_amount_is_rejected() {
        addLaptopToCart();
        calculateCart();
        Order order = createOrder();

        Response res = paymentService.processPayment(paymentRequest(order.getOrderId(), 1));

        res.then().statusCode(400);
        ApiResponse<PaymentAmountMismatch> body = ApiResponseParser.parse(res, PaymentAmountMismatch.class);
        assertThat(body.getCode()).isEqualTo("PAYMENT_AMOUNT_MISMATCH");
        assertThat(body.getData().getExpectedAmount()).isCloseTo(order.getTotal(), within(TOLERANCE));
        assertThat(body.getData().getProvidedAmount()).isCloseTo(1.0, within(TOLERANCE));
    }

    // ---------- helpers (each checks 200 + JSON and returns "data") ----------

    /**
     * The simulated gateway declines payments at random (400 PAYMENT_FAILED, retryAllowed=true).
     * Retries only that case, for the same order and amount, up to MAX_PAYMENT_ATTEMPTS in total.
     * Returns the first non-declined response; fails on any other error or after the last attempt.
     */
    private Response payWithRetry(String orderId, double amount) {
        Response res = null;
        for (int attempt = 1; attempt <= MAX_PAYMENT_ATTEMPTS; attempt++) {
            res = Allure.step("Payment attempt " + attempt + "/" + MAX_PAYMENT_ATTEMPTS,
                    () -> paymentService.processPayment(paymentRequest(orderId, amount)));
            log.info("Payment attempt {}/{} for order {} -> HTTP {}",
                    attempt, MAX_PAYMENT_ATTEMPTS, orderId, res.statusCode());

            if (!isRetryableDecline(res)) {
                assertThat(res.statusCode())
                        .as("Payment attempt %d failed with a non-retryable error: %s", attempt, res.asString())
                        .isBetween(200, 299);
                return res;
            }
            log.warn("Payment attempt {}/{} declined by the gateway (retry allowed): {}",
                    attempt, MAX_PAYMENT_ATTEMPTS, res.jsonPath().getString("data.reason"));
        }
        throw new AssertionError("Payment for order " + orderId + " still declined after "
                + MAX_PAYMENT_ATTEMPTS + " attempts. Last response: " + res.asString());
    }

    private static boolean isRetryableDecline(Response res) {
        return res.statusCode() == 400
                && "PAYMENT_FAILED".equals(res.jsonPath().getString("code"))
                && Boolean.TRUE.equals(res.jsonPath().get("data.retryAllowed"));
    }

    private UserDetails getUser() {
        Response res = authService.getUser(USER_ID);
        res.then().spec(okJson());
        return ApiResponseParser.parse(res, UserDetails.class).getData();
    }

    /** Adds laptop1 x1 and registers it for cleanup before any assertion. */
    private AddedCartItem addLaptopToCart() {
        Response res = cartService.addItem(USER_ID, addItemRequest(LAPTOP_ID, 1));
        res.then().spec(okJson());
        AddedCartItem item = ApiResponseParser.parse(res, AddedCartItem.class).getData();
        itemIdToCleanUp = item.getItemId();
        return item;
    }

    private Cart calculateCart() {
        Response res = cartService.calculate(USER_ID);
        res.then().spec(okJson());
        return ApiResponseParser.parse(res, Cart.class).getData();
    }

    private Cart getCart() {
        Response res = cartService.getCart(USER_ID);
        res.then().spec(okJson());
        return ApiResponseParser.parse(res, Cart.class).getData();
    }

    private Order createOrder() {
        Response res = orderService.createOrder(createOrderRequest(USER_ID));
        res.then().spec(okJson());
        return ApiResponseParser.parse(res, Order.class).getData();
    }

    private Order getOrder(String orderId) {
        Response res = orderService.getOrder(orderId);
        res.then().spec(okJson());
        return ApiResponseParser.parse(res, Order.class).getData();
    }

    /** /products endpoints are not wrapped in ApiResponse, so the body is the Product itself. */
    private int availableStock(String productId) {
        Response res = productService.getProduct(productId);
        res.then().statusCode(200);
        return new Gson().fromJson(res.asString(), Product.class).getAvailableQuantity();
    }
}
