package com.testautomation.helpers;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs method, URI, status and duration of every API call. */
public class ApiLoggingFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        log.info("API call: {} {}", request.getMethod(), request.getURI());
        Response response = ctx.next(request, responseSpec);
        log.info("API response: {} {} -> {} ({} ms)",
                request.getMethod(), request.getURI(), response.getStatusCode(), response.getTime());
        return response;
    }
}