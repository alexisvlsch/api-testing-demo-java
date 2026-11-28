package com.testautomation.ui.tests;

import com.testautomation.ui.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.testautomation.ui.support.UiTestData.BACKPACK;
import static com.testautomation.ui.support.UiTestData.FIRST_NAME;
import static com.testautomation.ui.support.UiTestData.LAST_NAME;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Checkout information validation")
class CheckoutValidationUiTest extends BaseUiTest {

    // caseName, firstName, lastName, postalCode, expected error ("" = field left empty)
    static Stream<Arguments> missingFields() {
        return Stream.of(
                Arguments.of("all fields empty", "", "", "", "Error: First Name is required"),
                Arguments.of("only first name", FIRST_NAME, "", "", "Error: Last Name is required"),
                Arguments.of("first and last name", FIRST_NAME, LAST_NAME, "", "Error: Postal Code is required"));
    }

    @ParameterizedTest(name = "{0} -> {4}")
    @MethodSource("missingFields")
    @DisplayName("Continue with a missing field shows the matching error")
    void missingFieldShowsError(String caseName, String firstName, String lastName,
                                String postalCode, String expectedError) {
        String error = loginAsStandardUser()
                .addToCart(BACKPACK)
                .header()
                .goToCart()
                .checkout()
                .fillInformation(firstName, lastName, postalCode)
                .continueExpectingError()
                .errorMessage();

        assertThat(error).isEqualTo(expectedError);
    }
}
