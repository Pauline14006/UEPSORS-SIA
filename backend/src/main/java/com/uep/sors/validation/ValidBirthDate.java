package com.uep.sors.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;
import java.time.LocalDate;

/**
 * A student's birth date: at least 16 years ago and at most 60 years ago.
 * Null passes here; @NotNull reports a missing date.
 */
@Documented
@Constraint(validatedBy = ValidBirthDate.Validator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBirthDate {
    String message() default "Enter a valid birth date";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidBirthDate, LocalDate> {
        @Override
        public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
            if (value == null) return true;
            LocalDate today = LocalDate.now();
            String problem = value.isAfter(today.minusYears(16)) ? "You must be at least 16 years old"
                    : value.isBefore(today.minusYears(60)) ? "Enter a valid birth date"
                    : null;
            if (problem == null) return true;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(problem).addConstraintViolation();
            return false;
        }
    }
}
