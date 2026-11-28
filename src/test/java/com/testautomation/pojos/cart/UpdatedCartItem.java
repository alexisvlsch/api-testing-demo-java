package com.testautomation.pojos.cart;

import com.google.gson.annotations.SerializedName;

/** "data" of PUT /cart/{userId}/items/{itemId}. Note: newQuantity, not quantity. */
public class UpdatedCartItem {
    @SerializedName("itemId")
    private String itemId;
    @SerializedName("totalPrice")
    private Double totalPrice;
    @SerializedName("newQuantity")
    private Integer newQuantity;

    public String getItemId() { return itemId; }
    public Double getTotalPrice() { return totalPrice; }
    public Integer getNewQuantity() { return newQuantity; }

    public UpdatedCartItem setItemId(String itemId) { this.itemId = itemId; return this; }
    public UpdatedCartItem setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; return this; }
    public UpdatedCartItem setNewQuantity(Integer newQuantity) { this.newQuantity = newQuantity; return this; }
}
