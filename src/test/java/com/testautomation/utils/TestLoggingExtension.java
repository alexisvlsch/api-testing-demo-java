package com.testautomation.utils;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs the start and result of each test. Add @ExtendWith(TestLoggingExtension.class) on a test class. */
public class TestLoggingExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback {
    private static final Logger log = LoggerFactory.getLogger(TestLoggingExtension.class);

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        log.info("START {}", testName(context));
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        String result = context.getExecutionException().isPresent() ? "FAILED" : "PASSED";
        log.info("END   {} -> {}", testName(context), result);
    }

    private String testName(ExtensionContext context) {
        return context.getRequiredTestClass().getSimpleName() + " > " + context.getDisplayName();
    }
}