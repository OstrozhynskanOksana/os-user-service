package com.onlinestore.user.web.dto;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.FieldSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;

public class UpdateUserProfileRequestTest {
    private static final List<String> BAD_PHONE = List.of(
            "+99876", "phone", "+38068548098a");

    private static final List<String> GOOD_PHONE = List.of(
            "+380685480983", "380685480983");

    @ParameterizedTest
    @FieldSource("BAD_PHONE")
    @EmptySource
    void validate_whenPhoneIsNotValid_returnsViolations(String phone) {
        assertThat(isValidPhone(phone)).isFalse();
    }

    @ParameterizedTest
    @FieldSource("GOOD_PHONE")
    @NullSource
    void validate_whenPhoneIsValid_returnsNoViolations(String phone) {
        assertThat(isValidPhone(phone)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("names")
    void validate_whenNameHasGivenLength_checksLimit(
            String firstName, String lastName, boolean valid) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            assertThat(factory.getValidator().validate(new UpdateUserProfileRequest(
                    firstName, lastName, "+380685480983")).isEmpty())
                    .isEqualTo(valid);
        }
    }

    private static Stream<Arguments> names() {
        String longest = "a".repeat(50);
        String tooLong = "a".repeat(51);
        return Stream.of(
                Arguments.of(longest, longest, true),
                Arguments.of(null, null, true),
                Arguments.of(tooLong, longest, false),
                Arguments.of(longest, tooLong, false));
    }

    private boolean isValidPhone(String phone) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            return validator.validate(new UpdateUserProfileRequest(
                    "firstName", "lastName", phone))
                    .isEmpty();
        }
    }
}
