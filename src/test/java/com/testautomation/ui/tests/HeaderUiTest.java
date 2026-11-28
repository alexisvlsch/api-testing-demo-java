package com.testautomation.ui.tests;

import com.testautomation.config.Config;
import com.testautomation.ui.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Header")
class HeaderUiTest extends BaseUiTest {

    @Test
    @DisplayName("Logout from the menu goes back to the login page")
    void logoutReturnsToLoginPage() {
        // logout() returns a LoginPage: its constructor fails if the login button never shows up.
        loginAsStandardUser().header().logout();

        assertThat(getDriver().getCurrentUrl()).isEqualTo(Config.getUiBaseUrl());
    }
}