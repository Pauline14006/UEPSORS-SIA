package com.uep.sors.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/** The value must be one of the official UEP programs in {@link UepPrograms}. */
@Documented
@Constraint(validatedBy = OfficialProgram.Validator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OfficialProgram {
    String message() default "Choose your program from the list";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<OfficialProgram, String> {
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return value == null || value.isBlank() || UepPrograms.isOfficial(value); // blank: @NotBlank reports it
        }
    }
}
