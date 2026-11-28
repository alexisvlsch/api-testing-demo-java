package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

/** "data" of DELETE /cart/{userId}/items/{itemId}. */
public class RemovedCartItem {
    @SerializedName("itemId")
    private String itemId;

    public String getItemId() { return itemId; }

    public RemovedCartItem setItemId(String itemId) { this.itemId = itemId; return this; }
}