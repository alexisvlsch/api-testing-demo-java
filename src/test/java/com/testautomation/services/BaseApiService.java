package com.testautomation.services;

import com.testautomation.helpers.RequestSpecFactory;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/** Single place where services get the base URI, headers and filters. */
public abstract class BaseApiService {

    // A fresh request per call: safe when test classes run in parallel.
    protected RequestSpecification request() {
        return given().spec(RequestSpecFactory.jsonSpec());
    }
}
