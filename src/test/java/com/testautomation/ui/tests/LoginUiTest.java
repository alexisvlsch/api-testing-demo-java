package com.testautomation.ui.tests;

import com.testautomation.config.Config;
import com.testautomation.ui.BaseUiTest;
import com.testautomation.ui.pages.InventoryPage;
import com.testautomation.ui.pages.LoginPage;
import com.testautomation.ui.support.UiTestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Login")
class LoginUiTest extends BaseUiTest {

    @Test
    @DisplayName("Valid credentials open the inventory page titled 'Products'")
    void validLoginOpensInventory() {
        InventoryPage inventory = loginAsStandardUser();

        assertThat(inventory.title()).isEqualTo("Products");
    }

    @Test
    @DisplayName("Locked out user sees the locked out error")
    void lockedOutUserSeesError() {
        String error = new LoginPage(getDriver())
                .loginExpectingError(UiTestData.LOCKED_OUT_USER, Config.getUiPassword())
                .errorMessage();

        assertThat(error).isEqualTo("Epic sadface: Sorry, this user has been locked out.");
    }

    @Test
    @DisplayName("Wrong password shows the credentials mismatch error")
    void wrongPasswordSeesError() {
        String error = new LoginPage(getDriver())
                .loginExpectingError(Config.getUiUsername(), Config.getUiPassword() + "_wrong")
                .errorMessage();

        assertThat(error).isEqualTo(
                "Epic sadface: Username and password do not match any user in this service");
    }

    @Test
    @DisplayName("Empty username shows 'Username is required'")
    void emptyUsernameSeesError() {
        String error = new LoginPage(getDriver())
                .loginExpectingError("", Config.getUiPassword())
                .errorMessage();

        assertThat(error).isEqualTo("Epic sadface: Username is required");
    }
}
