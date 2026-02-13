package com.example.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.*;
import java.util.regex.Pattern;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPhone.PhoneValidator.class)
@Documented
public @interface ValidPhone {
    String message() default "유효하지 않은 전화번호 형식입니다";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class PhoneValidator implements ConstraintValidator<ValidPhone, String> {
        private static final Pattern PHONE_PATTERN = Pattern.compile("^01[016789]-?\\d{3,4}-?\\d{4}$");

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || value.isEmpty()) {
                return true;
            }
            return PHONE_PATTERN.matcher(value).matches();
        }
    }
}
