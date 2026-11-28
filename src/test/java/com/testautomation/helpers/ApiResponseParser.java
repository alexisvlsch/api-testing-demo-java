package com.testautomation.helpers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.testautomation.pojos.ApiResponse;
import io.restassured.response.Response;

import java.lang.reflect.Type;

/** Turns a Rest Assured response body into ApiResponse<T> with Gson (handles the generic type). */
public final class ApiResponseParser {
    private static final Gson GSON = new Gson(); // Gson is thread-safe; ignores unknown JSON properties

    private ApiResponseParser() {}

    public static <T> ApiResponse<T> parse(Response response, Class<T> dataType) {
        Type type = TypeToken.getParameterized(ApiResponse.class, dataType).getType();
        return GSON.fromJson(response.asString(), type);
    }
}
