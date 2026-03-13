package com.example.user_management_microservice.dtos.validators.annotation;

import com.example.user_management_microservice.dtos.validators.AgeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom annotation to validate that an integer (e.g., age) meets a minimum value.
 * Can be used on fields, parameters, and records.
 */
@Target({
        ElementType.FIELD,
        ElementType.METHOD,
        ElementType.PARAMETER,
        ElementType.ANNOTATION_TYPE,
        ElementType.TYPE_USE,
        ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = AgeValidator.class)
public @interface AgeLimit {

    /**
     * Minimum allowed value (default: 18)
     */
    int value() default 18;

    /**
     * Validation failure message
     */
    String message() default "Age must be at least {value}";

    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
