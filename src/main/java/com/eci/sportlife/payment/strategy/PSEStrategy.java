package com.eci.sportlife.payment.strategy;

import com.eci.sportlife.payment.PaymentRequest;
import com.eci.sportlife.payment.PaymentResponse;
import java.util.UUID;

/**
 * Implementación concreta de PaymentStrategy para PSE.
 * PSE (Pagos Seguros en Línea) es una solución de pago electrónico colombiana.
 * 
 * Características especiales:
 * - El usuario elige su banco
 * - Redirige a la página del banco para autenticación
 * - El pago es asincrónico (resultado vía webhook o consulta)
 */
public class PSEStrategy implements PaymentStrategy {
    
    private static final String[] COLOMBIAN_BANKS = {
        "BANCO_BOGOTA", "BANCOLOMBIA", "BANCO_OCCIDENTE", 
        "BBVA", "CITIBANK", "DAVIVIENDA", "ITAU", "SANTANDER"
    };

    @Override
    public PaymentResponse process(PaymentRequest request) {
        // 1. Validaciones específicas de PSE
        if (request.getPayerEmail() == null || request.getPayerName() == null) {
            return new PaymentResponse.Builder()
                    .transactionId(generateTransactionId())
                    .status(PaymentResponse.PaymentStatus.ERROR)
                    .amount(request.getAmount())
                    .currency(request.getCurrency())
                    .errorMessage("Email y nombre del pagador son obligatorios para PSE")
                    .paymentMethodUsed("PSE")
                    .build();
        }

        // 2. Crea la transacción en PSE (simulado)
        String pseTransactionId = createPSETransaction(request);

        // 3. Retorna PENDING con información para redireccionamiento
        return new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .status(PaymentResponse.PaymentStatus.PENDING)
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .gatewayReference(pseTransactionId)
                .paymentMethodUsed("PSE")
                .build();
    }

    @Override
    public PaymentResponse validateWebhook(String payload) {
        // PSE envía confirmación vía webhook con resultado de la transacción
        
        try {
            // 1. Valida la firma (en producción)
            if (!verifyPSEWebhookSignature(payload)) {
                return new PaymentResponse.Builder()
                        .transactionId(generateTransactionId())
                        .status(PaymentResponse.PaymentStatus.ERROR)
                        .errorMessage("Firma del webhook PSE inválida")
                        .paymentMethodUsed("PSE")
                        .build();
            }

            // 2. Parsea el payload
            String pseTransactionId = extractPSETransactionId(payload);
            String status = extractStatusFromPayload(payload);

            if ("APPROVED".equals(status)) {
                return new PaymentResponse.Builder()
                        .transactionId(pseTransactionId)
                        .status(PaymentResponse.PaymentStatus.APPROVED)
                        .gatewayReference("PSE-" + UUID.randomUUID().toString().substring(0, 8))
                        .paymentMethodUsed("PSE")
                        .build();
            } else if ("DECLINED".equals(status)) {
                return new PaymentResponse.Builder()
                        .transactionId(pseTransactionId)
                        .status(PaymentResponse.PaymentStatus.DECLINED)
                        .errorMessage("Transacción rechazada en PSE")
                        .paymentMethodUsed("PSE")
                        .build();
            } else {
                return new PaymentResponse.Builder()
                        .transactionId(pseTransactionId)
                        .status(PaymentResponse.PaymentStatus.PENDING)
                        .errorMessage("Estatus de transacción: " + status)
                        .paymentMethodUsed("PSE")
                        .build();
            }
        } catch (Exception e) {
            return new PaymentResponse.Builder()
                    .transactionId(generateTransactionId())
                    .status(PaymentResponse.PaymentStatus.ERROR)
                    .errorMessage("Error procesando webhook PSE: " + e.getMessage())
                    .paymentMethodUsed("PSE")
                    .build();
        }
    }

    @Override
    public PaymentResponse getTransactionStatus(String transactionId) {
        // Consulta el estado de la transacción en PSE
        // Útil para polling cuando el webhook no llegó
        return new PaymentResponse.Builder()
                .transactionId(transactionId)
                .status(PaymentResponse.PaymentStatus.APPROVED)
                .paymentMethodUsed("PSE")
                .build();
    }

    @Override
    public PaymentResponse refund(String transactionId, String reason) {
        // Aquí PSE es más restrictivo: solo reembolsa en ventanas de tiempo específicas
        return new PaymentResponse.Builder()
                .transactionId(generateTransactionId())
                .status(PaymentResponse.PaymentStatus.PENDING)
                .errorMessage("Solicitud de reembolso enviada a PSE (puede tomar hasta 48 horas)")
                .gatewayReference("REFUND-" + UUID.randomUUID().toString().substring(0, 8))
                .paymentMethodUsed("PSE")
                .build();
    }

    // Métodos auxiliares
    private String createPSETransaction(PaymentRequest request) {
        // En producción, haría HTTP POST a PSE API
        // Aquí simulamos la creación
        String bankSelected = COLOMBIAN_BANKS[(int)(Math.random() * COLOMBIAN_BANKS.length)];
        return "PSE-" + bankSelected + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private boolean verifyPSEWebhookSignature(String payload) {
        // En producción, verifica HMAC-SHA256
        // Por ahora, simulamos validación
        return Math.random() < 0.95;
    }

    private String extractPSETransactionId(String payload) {
        // Parseador simple
        return "PSE-TRX-" + System.currentTimeMillis();
    }

    private String extractStatusFromPayload(String payload) {
        // Simulamos extracción de status
        double random = Math.random();
        if (random < 0.85) return "APPROVED";
        if (random < 0.95) return "DECLINED";
        return "PENDING";
    }

    private String generateTransactionId() {
        return "TRX-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }
}
