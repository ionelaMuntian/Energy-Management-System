package com.example.device_management_microservice.dtos.validators.annotation;

import com.example.device_management_microservice.dtos.validators.ConsumptionValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = ConsumptionValidator.class)
public @interface ConsumptionLimit {
    double max() default 10000;

    String message() default "Max consumption must not exceed {max} kWh";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}