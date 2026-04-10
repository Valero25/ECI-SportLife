package com.eci.sportlife.payment;

/**
 * Enum que representa los métodos de pago disponibles en el sistema.
 * Este enum es utilizado por el Factory Pattern para la creación
 * de procesadores de pago específicos.
 */
public enum PaymentMethod {
    CREDIT_CARD("Tarjeta de crédito"),
    PAYPAL("PayPal"),
    PSE("PSE - Pagos Seguros en Línea"),
    NEQUI("NEQUI");

    private final String description;

    PaymentMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
