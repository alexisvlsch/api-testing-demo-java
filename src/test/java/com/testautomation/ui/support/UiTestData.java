package com.testautomation.ui.support;

/**
 * Constants shared by UI tests.
 * No passwords here: every saucedemo user uses Config.getUiPassword().
 */
public final class UiTestData {
    public static final String LOCKED_OUT_USER = "locked_out_user";

    public static final String BACKPACK   = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    private UiTestData() {
    }
}