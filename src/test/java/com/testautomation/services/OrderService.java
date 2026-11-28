package com.testautomation.services;

import com.testautomation.pojos.order.CreateOrderRequest;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;

public class OrderService extends BaseApiService {

    public Response createOrder(CreateOrderRequest order) {
        return request()
                .body(order, ObjectMapperType.GSON)
                .when().post("/orders")
                .then().extract().response();
    }

    public Response getOrder(String orderId) {
        return request()
                .when().get("/orders/{orderId}", orderId)
                .then().extract().response();
    }
}
