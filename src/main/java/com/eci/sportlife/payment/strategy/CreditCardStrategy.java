package com.eci.sportlife.payment.strategy;

import com.eci.sportlife.payment.PaymentRequest;
import com.eci.sportlife.payment.PaymentResponse;
import java.util.UUID;

/**
 * Implementación concreta de PaymentStrategy para TARJETA DE CRÉDITO.
 * 
 * Emula la integración con un gateway de pago (ej: Stripe, Wompi, etc).
 * En producción, llamaría a APIs reales.
 */
public class CreditCardStrategy implements PaymentStrategy {
    
    @Override
    public PaymentResponse process(PaymentRequest request) {
        // 1. Validaciones específicas de tarjeta
        if (request.getCardToken() == null || request.getCardToken().isEmpty()) {
            return new PaymentResponse.Builder()
                    .transactionId(generateTransactionId())
                    .status(PaymentResponse.PaymentStatus.ERROR)
                    .amount(request.getAmount())
                    .currency(request.getCurrency())
                    .errorMessage("Token de tarjeta no válido")
                    .paymentMethodUsed("CREDIT_CARD")
                    .build();
        }

        // 2. Llama al gateway de pago (simulado aquí)
        boolean paymentApproved = simulateGatewayCall(request);

        // 3. Construye la respuesta
        PaymentResponse.Builder responseBuilder = new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .gatewayReference("GW-" + UUID.randomUUID().toString().substring(0, 8))
                .paymentMethodUsed("CREDIT_CARD");

        if (paymentApproved) {
            responseBuilder.status(PaymentResponse.PaymentStatus.APPROVED);
        } else {
            responseBuilder.status(PaymentResponse.PaymentStatus.DECLINED)
                    .errorMessage("La tarjeta fue rechazada por el banco");
        }

        return responseBuilder.build();
    }

    @Override
    public PaymentResponse validateWebhook(String payload) {
        // Las tarjetas de crédito generalmente no usan webhooks
        // Pero algunos gateways como Stripe sí lo hacen
        return new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .status(PaymentResponse.PaymentStatus.APPROVED)
                .errorMessage("Webhooks no soportados para tarjeta de crédito")
                .paymentMethodUsed("CREDIT_CARD")
                .build();
    }

    @Override
    public PaymentResponse getTransactionStatus(String transactionId) {
        // Consulta al gateway el estado actual de la transacción
        return new PaymentResponse.Builder()
                .transactionId(transactionId)
                .status(PaymentResponse.PaymentStatus.APPROVED)
                .paymentMethodUsed("CREDIT_CARD")
                .build();
    }

    @Override
    public PaymentResponse refund(String transactionId, String reason) {
        // Llama al endpoint de reembolso del gateway
        return new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .status(PaymentResponse.PaymentStatus.APPROVED)
                .gatewayReference("REFUND-" + UUID.randomUUID().toString().substring(0, 8))
                .paymentMethodUsed("CREDIT_CARD")
                .build();
    }

    // Métodos auxiliares
    private boolean simulateGatewayCall(PaymentRequest request) {
        // En producción, haría HTTP call real al gateway
        // Aquí simulamos un 90% de aprobación
        return Math.random() < 0.90;
    }

    private String generateTransactionId() {
        return "TRX-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }
}
