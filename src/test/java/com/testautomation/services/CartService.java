package com.testautomation.services;

import com.testautomation.pojos.cart.AddCartItemRequest;
import com.testautomation.pojos.cart.UpdateCartItemRequest;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;

public class CartService extends BaseApiService {

    public Response getCart(String userId) {
        return request()
                .when().get("/cart/{userId}", userId)
                .then().extract().response();
    }

    public Response addItem(String userId, AddCartItemRequest item) {
        return request()
                .body(item, ObjectMapperType.GSON)
                .when().post("/cart/{userId}/items", userId)
                .then().extract().response();
    }

    public Response updateItem(String userId, String itemId, UpdateCartItemRequest update) {
        return request()
                .body(update, ObjectMapperType.GSON)
                .when().put("/cart/{userId}/items/{itemId}", userId, itemId)
                .then().extract().response();
    }

    public Response removeItem(String userId, String itemId) {
        return request()
                .when().delete("/cart/{userId}/items/{itemId}", userId, itemId)
                .then().extract().response();
    }

    /** Fills subtotal, tax and total of the cart (they stay 0 until this is called). */
    public Response calculate(String userId) {
        return request()
                .when().post("/cart/{userId}/calculate", userId)
                .then().extract().response();
    }
}
