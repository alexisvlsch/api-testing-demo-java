package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

/** Body of POST /cart/{userId}/items. */
public class AddCartItemRequest {
    @SerializedName("productId")
    private String productId;
    @SerializedName("quantity")
    private Integer quantity;

    public String getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }

    public AddCartItemRequest setProductId(String productId) { this.productId = productId; return this; }
    public AddCartItemRequest setQuantity(Integer quantity) { this.quantity = quantity; return this; }
}
