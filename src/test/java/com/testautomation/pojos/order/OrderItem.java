package com.testautomation.pojos.order;

import com.google.gson.annotations.SerializedName;

/** One element of items[] in GET /orders/{orderId}. Only the field the tests need; others are ignored. */
public class OrderItem {
    @SerializedName("productId")
    private String productId;

    public String getProductId() { return productId; }

    public OrderItem setProductId(String productId) { this.productId = productId; return this; }
}
