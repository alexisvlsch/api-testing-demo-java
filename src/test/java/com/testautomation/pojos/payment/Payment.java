package com.testautomation.pojos.payment;

import com.google.gson.annotations.SerializedName;

/**
 * "data" of POST /payments/process (orderId, status, paymentId, amount)
 * and of GET /payments/{paymentId}/status (same + processedAt).
 */
public class Payment {
    @SerializedName("paymentId")
    private String paymentId;   // UUID
    @SerializedName("orderId")
    private String orderId;
    @SerializedName("amount")
    private Double amount;
    @SerializedName("status")
    private String status;      // SUCCESS
    @SerializedName("processedAt")
    private String processedAt;

    public String getPaymentId() { return paymentId; }
    public String getOrderId() { return orderId; }
    public Double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getProcessedAt() { return processedAt; }

    public Payment setPaymentId(String paymentId) { this.paymentId = paymentId; return this; }
    public Payment setOrderId(String orderId) { this.orderId = orderId; return this; }
    public Payment setAmount(Double amount) { this.amount = amount; return this; }
    public Payment setStatus(String status) { this.status = status; return this; }
    public Payment setProcessedAt(String processedAt) { this.processedAt = processedAt; return this; }
}
