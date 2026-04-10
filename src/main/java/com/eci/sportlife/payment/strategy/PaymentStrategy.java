package com.eci.sportlife.payment.strategy;

import com.eci.sportlife.payment.PaymentRequest;
import com.eci.sportlife.payment.PaymentResponse;

/**
 * STRATEGY PATTERN - Interface
 * 
 * Define el contrato para todos los procesadores de pago.
 * Permite intercambiar diferentes estrategias de pago en tiempo de ejecución
 * sin cambiar el código del cliente (OrderService).
 * 
 * POR QUÉ ES NECESARIO:
 * - Cada tipo de pago tiene algoritmos diferentes (tarjeta, PayPal, PSE)
 * - Sin esta interface, OrderService tendría un if/else gigante
 * - Strategy encapsula la lógica de cada medio de pago
 * - Fácil agregar nuevos tipos de pago sin modificar classes existentes (OCP)
 * 
 * BENEFICIOS:
 * ✓ Código más limpio y mantenible
 * ✓ Cumple con SRP (Single Responsibility Principle)
 * ✓ Cumple con OCP (Open/Closed Principle)
 * ✓ Cada estrategia es testeable de forma independiente
 */
public interface PaymentStrategy {
    
    /**
     * Procesa un pago con la estrategia específica.
     * 
     * @param request Solicitud de pago con todos los datos necesarios
     * @return Respuesta del procesamiento (aprobado, rechazado, pendiente, error)
     */
    PaymentResponse process(PaymentRequest request);
    
    /**
     * Valida el webhook recibido del proveedor de pagos.
     * Algunos proveedores (PayPal, PSE) envían confirmación vía webhook.
     * 
     * @param payload Payload del webhook (JSON)
     * @return Respuesta indicando si el webhook es válido
     */
    PaymentResponse validateWebhook(String payload);
    
    /**
     * Obtiene el estado actual de una transacción.
     * Útil para consultar si un pago pendiente fue aprobado.
     * 
     * @param transactionId ID de la transacción
     * @return Estado actual del pago
     */
    PaymentResponse getTransactionStatus(String transactionId);
    
    /**
     * Reembolsa una transacción aprobada.
     * 
     * @param transactionId ID de la transacción a reembolsar
     * @param reason Razón del reembolso
     * @return Respuesta del reembolso
     */
    PaymentResponse refund(String transactionId, String reason);
}
