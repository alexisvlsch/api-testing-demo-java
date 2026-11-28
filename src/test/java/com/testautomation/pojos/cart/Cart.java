package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/** "data" of GET /cart/{userId}. subtotal/total stay 0 until /calculate is called. */
public class Cart {
    @SerializedName("items")
    private List<CartItem> items;
    @SerializedName("subtotal")
    private Double subtotal;
    @SerializedName("total")
    private Double total;
    @SerializedName("userId")
    private String userId;
    @SerializedName("tax")
    private Double tax;
    @SerializedName("discountCode")
    private String discountCode;      // null when no discount applied
    @SerializedName("discountAmount")
    private Double discountAmount;

    public String getUserId() { return userId; }
    public Double getTax() { return tax; }
    public String getDiscountCode() { return discountCode; }
    public Double getDiscountAmount() { return discountAmount; }
    public List<CartItem> getItems() { return items; }
    public Double getSubtotal() { return subtotal; }
    public Double getTotal() { return total; }

    public Cart setItems(List<CartItem> items) { this.items = items; return this; }
    public Cart setSubtotal(Double subtotal) { this.subtotal = subtotal; return this; }
    public Cart setTotal(Double total) { this.total = total; return this; }
}
