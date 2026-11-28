package com.testautomation.services;

import com.testautomation.pojos.auth.LoginRequest;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;

public class AuthService extends BaseApiService {

    public Response login(LoginRequest loginRequest) {
        return request()
                .body(loginRequest, ObjectMapperType.GSON)
                .when().post("/auth/login")
                .then().extract().response();
    }

    public Response getUser(String userId) {
        return request()
                .when().get("/auth/user/{userId}", userId)
                .then().extract().response();
    }
}
