package com.testautomation.pojos.payment;

import com.google.gson.annotations.SerializedName;

/** "data" of the 400 PAYMENT_AMOUNT_MISMATCH error of POST /payments/process. */
public class PaymentAmountMismatch {
    @SerializedName("providedAmount")
    private Double providedAmount;
    @SerializedName("expectedAmount")
    private Double expectedAmount;
    @SerializedName("orderId")
    private String orderId;

    public Double getProvidedAmount() { return providedAmount; }
    public Double getExpectedAmount() { return expectedAmount; }
    public String getOrderId() { return orderId; }

    public PaymentAmountMismatch setProvidedAmount(Double providedAmount) { this.providedAmount = providedAmount; return this; }
    public PaymentAmountMismatch setExpectedAmount(Double expectedAmount) { this.expectedAmount = expectedAmount; return this; }
    public PaymentAmountMismatch setOrderId(String orderId) { this.orderId = orderId; return this; }
}
