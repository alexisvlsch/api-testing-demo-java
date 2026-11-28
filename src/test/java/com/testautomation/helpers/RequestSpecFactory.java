package com.testautomation.helpers;

import com.testautomation.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.config.HttpClientConfig.httpClientConfig;

public final class RequestSpecFactory {
    private RequestSpecFactory() {}

    public static RequestSpecification jsonSpec() {
        // Configure Apache HttpClient 4.x timeouts via RestAssured
        RestAssuredConfig cfg = RestAssuredConfig.config()
                .httpClient(
                        httpClientConfig()
                                .setParam("http.connection.timeout", Config.connectTimeoutMs())
                                .setParam("http.socket.timeout", Config.readTimeoutMs())
                );

        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUri())
                .setConfig(cfg)
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addFilter(new AllureRestAssured())   // request/response attached to the Allure report
                .addFilter(new ApiLoggingFilter())    // one SLF4J line per API call
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .log(LogDetail.BODY)
                .build();
    }

    /** 200 + JSON: every successful call, including creation (this API returns 200, not 201). */
    public static ResponseSpecification okJson() {
        return jsonResponse(200);
    }

    /** 404 + JSON: USER_NOT_FOUND, PRODUCT_NOT_FOUND, CART_ITEM_NOT_FOUND. */
    public static ResponseSpecification notFoundJson() {
        return jsonResponse(404);
    }

    // A new spec per call: nothing shared between parallel test classes.
    private static ResponseSpecification jsonResponse(int statusCode) {
        return new ResponseSpecBuilder()
                .expectStatusCode(statusCode)
                .expectContentType(ContentType.JSON)
                .build();
    }
}
