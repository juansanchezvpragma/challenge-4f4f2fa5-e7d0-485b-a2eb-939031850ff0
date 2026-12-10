package com.ecommerce.common;

/** Validaciones de entrada compartidas por los servicios. */
public final class Validations {

    private Validations() {
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " es obligatorio");
        }
        return value;
    }

    public static int requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero: " + quantity);
        }
        return quantity;
    }
}
