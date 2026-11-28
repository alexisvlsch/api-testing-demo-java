package com.testautomation.helpers;

import com.testautomation.config.Config;
import com.testautomation.pojos.auth.LoginRequest;
import com.testautomation.pojos.cart.AddCartItemRequest;
import com.testautomation.pojos.cart.UpdateCartItemRequest;
import com.testautomation.pojos.order.CreateOrderRequest;
import com.testautomation.pojos.payment.PaymentRequest;

/** Builds request bodies for the tests. Each call returns a new object: nothing shared between tests. */
public final class TestDataFactory {
    private TestDataFactory() {}

    /** Login with the credentials from the env config (api.username / api.password). */
    public static LoginRequest validLoginRequest() {
        return new LoginRequest()
                .setUsername(Config.getApiUsername())
                .setPassword(Config.getApiPassword());
    }

    /** Configured username with a password that is guaranteed to be wrong. */
    public static LoginRequest wrongPasswordLoginRequest() {
        return validLoginRequest().setPassword(Config.getApiPassword() + "-wrong");
    }

    public static AddCartItemRequest addItemRequest(String productId, int quantity) {
        return new AddCartItemRequest().setProductId(productId).setQuantity(quantity);
    }

    public static UpdateCartItemRequest updateItemRequest(int quantity) {
        return new UpdateCartItemRequest().setQuantity(quantity);
    }

    public static CreateOrderRequest createOrderRequest(String userId) {
        return new CreateOrderRequest().setUserId(userId);
    }

    public static PaymentRequest paymentRequest(String orderId, double amount) {
        return new PaymentRequest().setOrderId(orderId).setAmount(amount);
    }
}
