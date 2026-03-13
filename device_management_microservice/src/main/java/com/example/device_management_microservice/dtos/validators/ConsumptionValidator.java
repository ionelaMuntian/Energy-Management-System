package com.example.device_management_microservice.dtos.validators;

import com.example.device_management_microservice.dtos.validators.annotation.ConsumptionLimit;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ConsumptionValidator implements ConstraintValidator<ConsumptionLimit, Double> {
    private double maxAllowed;

    @Override
    public void initialize(ConsumptionLimit constraintAnnotation) {
        this.maxAllowed = constraintAnnotation.max();
    }

    @Override
    public boolean isValid(Double value, ConstraintValidatorContext context) {
        return value == null || value <= maxAllowed;
    }
}
