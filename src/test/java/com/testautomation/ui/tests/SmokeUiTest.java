package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SmokeUiTest extends BaseUiTest {

    @Test
    @DisplayName("Login page opens with title 'Swag Labs'")
    void loginPageOpens() {
        assertThat(getDriver().getTitle()).isEqualTo("Swag Labs");
    }
}
