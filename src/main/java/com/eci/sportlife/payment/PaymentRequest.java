package com.eci.sportlife.payment;

import java.time.LocalDateTime;

/**
 * Representa la solicitud de pago que se envía al procesador.
 * Por qué es importante:
 * - Encapsula todos los datos necesarios para procesar un pago
 * - Facilita validaciones centralizadas
 * - Reduce acoplamiento entre controladores y servicios de pago
 */
public class PaymentRequest {
    private String orderId;
    private Long amount; // en centavos (COP * 100)
    private String currency;
    private String cardToken; // para tarjeta
    private String payerEmail;
    private String payerName;
    private String reference;
    private String description;
    private LocalDateTime timestamp;

    // Constructor privado para forzar uso de builder
    private PaymentRequest(Builder builder) {
        this.orderId = builder.orderId;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.cardToken = builder.cardToken;
        this.payerEmail = builder.payerEmail;
        this.payerName = builder.payerName;
        this.reference = builder.reference;
        this.description = builder.description;
        this.timestamp = builder.timestamp;
    }

    // Getters
    public String getOrderId() { return orderId; }
    public Long getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getCardToken() { return cardToken; }
    public String getPayerEmail() { return payerEmail; }
    public String getPayerName() { return payerName; }
    public String getReference() { return reference; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }

    // Builder
    public static class Builder {
        private String orderId;
        private Long amount;
        private String currency = "COP";
        private String cardToken;
        private String payerEmail;
        private String payerName;
        private String reference;
        private String description;
        private LocalDateTime timestamp = LocalDateTime.now();

        public Builder orderId(String orderId) {
            this.orderId = orderId;
            return this;
        }

        public Builder amount(Long amount) {
            this.amount = amount;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder cardToken(String cardToken) {
            this.cardToken = cardToken;
            return this;
        }

        public Builder payerEmail(String payerEmail) {
            this.payerEmail = payerEmail;
            return this;
        }

        public Builder payerName(String payerName) {
            this.payerName = payerName;
            return this;
        }

        public Builder reference(String reference) {
            this.reference = reference;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public PaymentRequest build() {
            if (orderId == null || orderId.isEmpty()) {
                throw new IllegalArgumentException("orderId es obligatorio");
            }
            if (amount == null || amount <= 0) {
                throw new IllegalArgumentException("amount debe ser mayor a 0");
            }
            if (payerEmail == null || payerEmail.isEmpty()) {
                throw new IllegalArgumentException("payerEmail es obligatorio");
            }
            return new PaymentRequest(this);
        }
    }
}
