package com.example.user_management_microservice.dtos.validators;

import com.example.user_management_microservice.dtos.validators.annotation.AgeLimit;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AgeValidator implements ConstraintValidator<AgeLimit, Integer> {

    private int minimumAge;

    @Override
    public void initialize(AgeLimit constraintAnnotation) {
        this.minimumAge = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(Integer age, ConstraintValidatorContext context) {
        // Null age should be handled by @NotNull elsewhere
        if (age == null) return true;
        return age >= minimumAge;
    }
}
