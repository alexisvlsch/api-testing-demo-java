package com.testautomation.pojos.order;

import com.google.gson.annotations.SerializedName;

/** Body of POST /orders. */
public class CreateOrderRequest {
    @SerializedName("userId")
    private String userId;

    public String getUserId() { return userId; }

    public CreateOrderRequest setUserId(String userId) { this.userId = userId; return this; }
}
