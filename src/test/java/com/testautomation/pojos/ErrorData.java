package com.testautomation.pojos;

import com.google.gson.annotations.SerializedName;

/** "data" of the 404 errors: only the field matching the error is filled, the others stay null. */
public class ErrorData {
    @SerializedName("userId")
    private String userId;       // USER_NOT_FOUND
    @SerializedName("productId")
    private String productId;    // PRODUCT_NOT_FOUND
    @SerializedName("itemId")
    private String itemId;       // CART_ITEM_NOT_FOUND

    public String getUserId() { return userId; }
    public String getProductId() { return productId; }
    public String getItemId() { return itemId; }

    public ErrorData setUserId(String userId) { this.userId = userId; return this; }
    public ErrorData setProductId(String productId) { this.productId = productId; return this; }
    public ErrorData setItemId(String itemId) { this.itemId = itemId; return this; }
}
