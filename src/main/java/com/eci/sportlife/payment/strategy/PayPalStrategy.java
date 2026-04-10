package com.eci.sportlife.payment.strategy;

import com.eci.sportlife.payment.PaymentRequest;
import com.eci.sportlife.payment.PaymentResponse;
import java.util.UUID;

/**
 * Implementación concreta de PaymentStrategy para PAYPAL.
 * 
 * Características especiales de PayPal:
 * - Requiere redirección a página de PayPal
 * - El pago es asincrónico (webhooks)
 * - Primero retorna PENDING, luego se confirma vía webhook
 */
public class PayPalStrategy implements PaymentStrategy {
    
    // private static final String PAYPAL_REDIRECT_BASE = "https://www.sandbox.paypal.com/checkoutnow";
    
    @Override
    public PaymentResponse process(PaymentRequest request) {
        // 1. Validaciones específicas de PayPal
        if (request.getPayerEmail() == null || !request.getPayerEmail().contains("@")) {
            return new PaymentResponse.Builder()
                    .transactionId(generateTransactionId())
                    .status(PaymentResponse.PaymentStatus.ERROR)
                    .amount(request.getAmount())
                    .currency(request.getCurrency())
                    .errorMessage("Email de pagador no válido para PayPal")
                    .paymentMethodUsed("PAYPAL")
                    .build();
        }

        // 2. Crea la sesión en PayPal (simulado)
        String paypalSessionId = createPayPalSession(request);

        // 3. Retorna PENDING con la URL de redirección
        return new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .status(PaymentResponse.PaymentStatus.PENDING)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .gatewayReference(paypalSessionId)
                .paymentMethodUsed("PAYPAL")
                .build();
    }

    @Override
    public PaymentResponse validateWebhook(String payload) {
        // PayPal envía confirmación vía webhook
        // Este método valida la firma del webhook y procesa la confirmación
        
        try {
            // 1. Valida la firma del webhook
            if (!verifyWebhookSignature(payload)) {
                return new PaymentResponse.Builder()
                        .transactionId(generateTransactionId())
                        .status(PaymentResponse.PaymentStatus.ERROR)
                        .errorMessage("Firma del webhook inválida")
                        .paymentMethodUsed("PAYPAL")
                        .build();
            }

            // 2. Parsea el payload JSON
            String transactionId = extractTransactionIdFromPayload(payload);
            boolean paymentCompleted = payload.contains("PAYMENT.CAPTURE.COMPLETED");

            if (paymentCompleted) {
                return new PaymentResponse.Builder()
                        .transactionId(transactionId)
                        .status(PaymentResponse.PaymentStatus.APPROVED)
                        .gatewayReference("PAYPAL-" + UUID.randomUUID().toString().substring(0, 8))
                        .paymentMethodUsed("PAYPAL")
                        .build();
            } else {
                return new PaymentResponse.Builder()
                        .transactionId(transactionId)
                        .status(PaymentResponse.PaymentStatus.DECLINED)
                        .errorMessage("Pago no completado en PayPal")
                        .paymentMethodUsed("PAYPAL")
                        .build();
            }
        } catch (Exception e) {
            return new PaymentResponse.Builder()
                    .transactionId(generateTransactionId())
                    .status(PaymentResponse.PaymentStatus.ERROR)
                    .errorMessage("Error procesando webhook: " + e.getMessage())
                    .paymentMethodUsed("PAYPAL")
                    .build();
        }
    }

    @Override
    public PaymentResponse getTransactionStatus(String transactionId) {
        // Consulta PayPal por el estado
        return new PaymentResponse.Builder()
                .transactionId(transactionId)
                .status(PaymentResponse.PaymentStatus.APPROVED)
                .paymentMethodUsed("PAYPAL")
                .build();
    }

    @Override
    public PaymentResponse refund(String transactionId, String reason) {
        // Solicita reembolso a PayPal
        return new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .status(PaymentResponse.PaymentStatus.APPROVED)
                .gatewayReference("REFUND-" + UUID.randomUUID().toString().substring(0, 8))
                .paymentMethodUsed("PAYPAL")
                .build();
    }

    // Métodos auxiliares
    private String createPayPalSession(PaymentRequest request) {
        // En producción, haría HTTP POST a PayPal API
        // Aquí simulamos la creación
        return "PAYPAL-SESSION-" + UUID.randomUUID().toString();
    }

    private boolean verifyWebhookSignature(String payload) {
        // En producción, verificaría la firma HMAC-SHA256
        // Por ahora, simulamos validación positiva 95% de las veces
        return Math.random() < 0.95;
    }

    private String extractTransactionIdFromPayload(String payload) {
        // Parseador simple (en producción usaría JSON parser)
        return "PAYPAL-TRX-" + System.currentTimeMillis();
    }

    private String generateTransactionId() {
        return "TRX-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }
}
