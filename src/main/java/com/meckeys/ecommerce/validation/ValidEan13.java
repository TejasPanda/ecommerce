package com.meckeys.ecommerce.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = Ean13Validator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEan13 {

    String message() default "Invalid EAN-13 barcode";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}