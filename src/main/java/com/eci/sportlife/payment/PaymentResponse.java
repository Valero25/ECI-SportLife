package com.eci.sportlife.payment;

import java.time.LocalDateTime;

/**
 * Representa la respuesta del procesador de pago.
 * Encapsula el resultado de intentar procesar un pago.
 */
public class PaymentResponse {
    private String transactionId;
    private PaymentStatus status;
    private Long amount;
    private String currency;
    private String gatewayReference;
    private String errorMessage;
    private LocalDateTime processedAt;
    private String paymentMethodUsed;

    public enum PaymentStatus {
        APPROVED("Pago aprobado"),
        DECLINED("Pago rechazado"),
        PENDING("Pago pendiente"),
        ERROR("Error en el procesamiento");

        private final String description;

        PaymentStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    private PaymentResponse(Builder builder) {
        this.transactionId = builder.transactionId;
        this.status = builder.status;
        this.amount = builder.amount;
        this.currency = builder.currency;
        this.gatewayReference = builder.gatewayReference;
        this.errorMessage = builder.errorMessage;
        this.processedAt = builder.processedAt;
        this.paymentMethodUsed = builder.paymentMethodUsed;
    }

    public static class Builder {
        private String transactionId;
        private PaymentStatus status;
        private Long amount;
        private String currency;
        private String gatewayReference;
        private String errorMessage;
        private LocalDateTime processedAt = LocalDateTime.now();
        private String paymentMethodUsed;

        public Builder transactionId(String transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public Builder status(PaymentStatus status) {
            this.status = status;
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

        public Builder gatewayReference(String gatewayReference) {
            this.gatewayReference = gatewayReference;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder processedAt(LocalDateTime processedAt) {
            this.processedAt = processedAt;
            return this;
        }

        public Builder paymentMethodUsed(String paymentMethodUsed) {
            this.paymentMethodUsed = paymentMethodUsed;
            return this;
        }

        public PaymentResponse build() {
            if (transactionId == null || transactionId.isEmpty()) {
                throw new IllegalArgumentException("transactionId es obligatorio");
            }
            if (status == null) {
                throw new IllegalArgumentException("status es obligatorio");
            }
            return new PaymentResponse(this);
        }
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public PaymentStatus getStatus() { return status; }
    public Long getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getGatewayReference() { return gatewayReference; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public String getPaymentMethodUsed() { return paymentMethodUsed; }

    public boolean isApproved() {
        return status == PaymentStatus.APPROVED;
    }

    public boolean isDeclined() {
        return status == PaymentStatus.DECLINED;
    }

    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

    @Override
    public String toString() {
        return "PaymentResponse{" +
                "transactionId='" + transactionId + '\'' +
                ", status=" + status +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", processedAt=" + processedAt +
                '}';
    }
}
