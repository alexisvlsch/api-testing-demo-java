package com.testautomation.pojos.order;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * "data" of POST /orders (orderId, status, total, createdAt only)
 * and of GET /orders/{orderId} (all fields).
 */
public class Order {
    @SerializedName("orderId")
    private String orderId;     // UUID
    @SerializedName("userId")
    private String userId;
    @SerializedName("items")
    private List<OrderItem> items;
    @SerializedName("total")
    private Double total;
    @SerializedName("status")
    private String status;      // CREATED, then PAID
    @SerializedName("paymentId")
    private String paymentId;   // null before payment
    @SerializedName("createdAt")
    private String createdAt;

    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public List<OrderItem> getItems() { return items; }
    public Double getTotal() { return total; }
    public String getStatus() { return status; }
    public String getPaymentId() { return paymentId; }
    public String getCreatedAt() { return createdAt; }

    public Order setOrderId(String orderId) { this.orderId = orderId; return this; }
    public Order setUserId(String userId) { this.userId = userId; return this; }
    public Order setItems(List<OrderItem> items) { this.items = items; return this; }
    public Order setTotal(Double total) { this.total = total; return this; }
    public Order setStatus(String status) { this.status = status; return this; }
    public Order setPaymentId(String paymentId) { this.paymentId = paymentId; return this; }
    public Order setCreatedAt(String createdAt) { this.createdAt = createdAt; return this; }
}
