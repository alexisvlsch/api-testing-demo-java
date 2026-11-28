package com.testautomation.pojos.payment;

import com.google.gson.annotations.SerializedName;

/** Body of POST /payments/process. */
public class PaymentRequest {
    @SerializedName("orderId")
    private String orderId;
    @SerializedName("amount")
    private Double amount;      // sent as is: no rounding

    public String getOrderId() { return orderId; }
    public Double getAmount() { return amount; }

    public PaymentRequest setOrderId(String orderId) { this.orderId = orderId; return this; }
    public PaymentRequest setAmount(Double amount) { this.amount = amount; return this; }
}
