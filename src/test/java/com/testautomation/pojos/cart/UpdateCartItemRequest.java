package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

/** Body of PUT /cart/{userId}/items/{itemId}. */
public class UpdateCartItemRequest {
    @SerializedName("quantity")
    private Integer quantity;

    public Integer getQuantity() { return quantity; }

    public UpdateCartItemRequest setQuantity(Integer quantity) { this.quantity = quantity; return this; }
}
