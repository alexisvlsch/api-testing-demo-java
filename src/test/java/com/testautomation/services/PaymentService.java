package com.testautomation.services;

import com.testautomation.pojos.payment.PaymentRequest;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;

public class PaymentService extends BaseApiService {

    public Response processPayment(PaymentRequest payment) {
        return request()
                .body(payment, ObjectMapperType.GSON)
                .when().post("/payments/process")
                .then().extract().response();
    }

    public Response getPaymentStatus(String paymentId) {
        return request()
                .when().get("/payments/{paymentId}/status", paymentId)
                .then().extract().response();
    }
}
