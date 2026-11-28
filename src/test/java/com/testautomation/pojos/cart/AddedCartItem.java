package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

/** "data" of POST /cart/{userId}/items. No productId / totalPrice here (unlike CartItem). */
public class AddedCartItem {
    @SerializedName("itemId")
    private String itemId;      // UUID
    @SerializedName("productName")
    private String productName;
    @SerializedName("unitPrice")
    private Double unitPrice;
    @SerializedName("quantity")
    private Integer quantity;

    public String getItemId() { return itemId; }
    public String getProductName() { return productName; }
    public Double getUnitPrice() { return unitPrice; }
    public Integer getQuantity() { return quantity; }

    public AddedCartItem setItemId(String itemId) { this.itemId = itemId; return this; }
    public AddedCartItem setProductName(String productName) { this.productName = productName; return this; }
    public AddedCartItem setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; return this; }
    public AddedCartItem setQuantity(Integer quantity) { this.quantity = quantity; return this; }
}
