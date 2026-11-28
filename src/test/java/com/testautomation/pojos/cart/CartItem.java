package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

/** One element of items[] in GET /cart/{userId}. */
public class CartItem {
    @SerializedName("itemId")
    private String itemId;
    @SerializedName("productId")
    private String productId;
    @SerializedName("productName")
    private String productName;
    @SerializedName("unitPrice")
    private Double unitPrice;
    @SerializedName("quantity")
    private Integer quantity;
    @SerializedName("totalPrice")
    private Double totalPrice;

    public String getItemId() { return itemId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public Double getUnitPrice() { return unitPrice; }
    public Integer getQuantity() { return quantity; }
    public Double getTotalPrice() { return totalPrice; }

    public CartItem setItemId(String itemId) { this.itemId = itemId; return this; }
    public CartItem setProductId(String productId) { this.productId = productId; return this; }
    public CartItem setProductName(String productName) { this.productName = productName; return this; }
    public CartItem setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; return this; }
    public CartItem setQuantity(Integer quantity) { this.quantity = quantity; return this; }
    public CartItem setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; return this; }
}
