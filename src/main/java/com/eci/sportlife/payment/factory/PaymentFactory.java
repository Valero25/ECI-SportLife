package com.eci.sportlife.payment.factory;

import com.eci.sportlife.payment.PaymentMethod;
import com.eci.sportlife.payment.strategy.*;

/**
 * FACTORY PATTERN - PaymentFactory
 * 
 * Centraliza la creación de procesadores de pago basado en el tipo de pago.
 * 
 * POR QUÉ ES NECESARIO:
 * - Desacopla la lógica de creación de los procesadores concretos
 * - OrderService solo conoce esta factory, no los detalles de cada procesador
 * - Fácil agregar nuevos tipos de pago sin modificar OrderService
 * - Cambios en la inicialización de un procesador solo afectan este factory
 * 
 * BENEFICIOS:
 * ✓ Código más limpio en OrderService
 * ✓ Fácil extensión con nuevos medios de pago
 * ✓ Lógica de creación centralizada
 * ✓ Cumple con DIP (Dependency Inversion Principle)
 * 
 * EJEMPLO DE USO:
 * 
 *    PaymentFactory factory = new PaymentFactory();
 *    PaymentStrategy strategy = factory.createStrategy(PaymentMethod.CREDIT_CARD);
 *    PaymentResponse response = strategy.process(paymentRequest);
 */
public class PaymentFactory {
    
    /**
     * Crea la estrategia de pago apropiada basada en el método seleccionado.
     * 
     * @param method El tipo de pago (CREDIT_CARD, PAYPAL, PSE, NEQUI)
     * @return Una instancia de PaymentStrategy lista para procesar pagos
     * @throws IllegalArgumentException si el método de pago no es soportado
     */
    public PaymentStrategy createStrategy(PaymentMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("El método de pago no puede ser nulo");
        }

        return switch(method) {
            case CREDIT_CARD -> new CreditCardStrategy();
            case PAYPAL -> new PayPalStrategy();
            case PSE -> new PSEStrategy();
            case NEQUI -> createNEQUIStrategy(); // Extensión futura
            default -> throw new IllegalArgumentException(
                    "Método de pago no soportado: " + method.getDescription()
            );
        };
    }

    /**
     * Reservado para extensión futura.
     * Cuando se implementa NEQUI, reemplaza esta línea con: new NEQUIStrategy()
     */
    private PaymentStrategy createNEQUIStrategy() {
        throw new UnsupportedOperationException(
                "NEQUI aún no está implementado. Próximamente disponible."
        );
    }

    /**
     * Valida si un tipo de pago es soportado.
     * Útil para validar en controladores antes de procesar.
     */
    public boolean isSupported(PaymentMethod method) {
        try {
            createStrategy(method);
            return true;
        } catch (IllegalArgumentException | UnsupportedOperationException e) {
            return false;
        }
    }

    /**
     * Obtiene la descripción del método de pago.
     * Útil para mostrar en UI.
     */
    public String getMethodDescription(PaymentMethod method) {
        if (method == null) {
            return "No especificado";
        }
        return method.getDescription();
    }
}
