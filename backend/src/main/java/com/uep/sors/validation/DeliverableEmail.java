package com.uep.sors.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.annotation.*;
import java.util.regex.Pattern;

/**
 * An email address that can receive the login code: a valid address whose domain has a mail
 * server. Each problem gets its own message so the form can say exactly what to fix.
 */
@Documented
@Constraint(validatedBy = DeliverableEmail.Validator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DeliverableEmail {
    String message() default "Enter a valid email address";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<DeliverableEmail, String> {
        /** local@domain.tld: no spaces, one @, a dot in the domain, a 2+ letter ending. */
        private static final Pattern FORMAT = Pattern.compile(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

        @Autowired private EmailDomainChecker domainChecker;

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || value.isBlank()) return true; // @NotBlank reports it
            String email = value.trim();
            String problem = null;
            if (email.length() > 254) problem = "Email address is too long";
            else if (!FORMAT.matcher(email).matches() || email.contains(".."))
                problem = "Enter a valid email address, like juan@gmail.com";
            else if (domainChecker != null && !domainChecker.canReceiveMail(email.substring(email.indexOf('@') + 1)))
                problem = "\"" + email.substring(email.indexOf('@') + 1) + "\" cannot receive email. Check the spelling";
            if (problem == null) return true;
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(problem.replace("{", "\\{").replace("$", "\\$"))
                    .addConstraintViolation();
            return false;
        }
    }
}
