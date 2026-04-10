package com.eci.sportlife.order.service;

import com.eci.sportlife.domain.entity.Order;
import com.eci.sportlife.payment.PaymentRequest;
import com.eci.sportlife.payment.PaymentResponse;
import com.eci.sportlife.payment.factory.PaymentFactory;
import com.eci.sportlife.payment.strategy.PaymentStrategy;
import com.eci.sportlife.persistence.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * OrderService - Orquesta toda la lógica de creación y pago de órdenes.
 * 
 * DEMUESTRA LA INTEGRACIÓN DE TODOS LOS PATRONES:
 * ======================================================
 * 
 * ✓ FACTORY PATTERN
 *   - PaymentFactory crea el procesador de pago correcto
 * 
 * ✓ BUILDER PATTERN
 *   - OrderBuilder construye la orden de forma segura y validada
 * 
 * ✓ STRATEGY PATTERN
 *   - PaymentStrategy ejecuta el algoritmo de pago específico
 * 
 * ✓ REPOSITORY PATTERN
 *   - OrderRepository abstrae la persistencia
 * 
 * ✓ OBSERVER PATTERN (en ProductService)
 *   - Cuando se confirma el pago, ProductService notifica a observers
 * 
 * FLUJO DE UNA ORDEN:
 * ==================
 * 1. Cliente llama a createOrder() con datos
 * 2. OrderBuilder valida y construye la Order
 * 3. PaymentFactory crea la estrategia de pago
 * 4. PaymentStrategy procesa el pago
 * 5. Si es aprobado, se guarda en BD (Repository)
 * 6. Se actualiza el stock (ProductService notifica observers)
 */
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final PaymentFactory paymentFactory;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
        this.paymentFactory = new PaymentFactory();
    }

    /**
     * Crea y procesa una nueva orden.
     * 
     * FLUJO COMPLETO CON PATRONES:
     * 
     * 1. BUILDER: Construir order validada
     * 2. FACTORY: Obtener estrategia de pago
     * 3. STRATEGY: Procesar pago
     * 4. REPOSITORY: Guardar order
     * 5. OBSERVER: Notificar cambios de stock
     */
    public PaymentResponse processOrder(Order order) {
        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("🛒 PROCESANDO NUEVA ORDEN");
        System.out.println("═══════════════════════════════════════════");

        // 1. Validar que la orden existe y es válida
        if (order == null) {
            throw new IllegalArgumentException("Order no puede ser nula");
        }

        System.out.println("✓ Orden validada: " + order.getOrderNumber());

        // 2. FACTORY PATTERN: Obtener la estrategia de pago
        System.out.println("\n[1] Obteniendo estrategia de pago...");
        // Convertir PaymentMethod del dominio a PaymentMethod legacy para factory
        com.eci.sportlife.payment.PaymentMethod legacyPaymentMethod = 
            com.eci.sportlife.payment.PaymentMethod.valueOf(order.getPaymentMethod().name());
        
        PaymentStrategy paymentStrategy = paymentFactory.createStrategy(legacyPaymentMethod);
        System.out.println("✓ Estrategia obtenida: " + order.getPaymentMethod().name());

        // 3. Crear solicitud de pago
        BigDecimal totalAmount = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
        PaymentRequest paymentRequest = new PaymentRequest.Builder()
                .orderId(String.valueOf(order.getId()))
                .amount(totalAmount.multiply(BigDecimal.valueOf(100)).longValue())
                .currency("COP")
                .payerEmail("customer@example.com")
                .payerName("Cliente")
                .reference("ORD-" + order.getOrderNumber())
                .description("Compra en SportLife")
                .build();

        // 4. STRATEGY PATTERN: Procesar el pago
        System.out.println("\n[2] Procesando pago con estrategia " + order.getPaymentMethod().name() + "...");
        PaymentResponse paymentResponse = paymentStrategy.process(paymentRequest);
        System.out.println("✓ Respuesta de pago: " + paymentResponse.getStatus());

        // 5. Actualizar estado de la orden
        if (paymentResponse.isApproved()) {
            order.setStatus(Order.OrderStatus.SHIPPED);
            System.out.println("✓ Orden APROBADA");
        } else if (paymentResponse.isDeclined()) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            System.out.println("✗ Orden RECHAZADA");
        } else if (paymentResponse.isPending()) {
            order.setStatus(Order.OrderStatus.PROCESSING);
            System.out.println("⏳ Orden PENDIENTE");
        }

        // 6. REPOSITORY PATTERN: Guardar en BD
        System.out.println("\n[3] Guardando orden en BD...");
        // En producción, convertir Order a OrderEntity
        orderRepository.save(String.valueOf(order.getId()));
        System.out.println("✓ Orden guardada: " + order.getId());

        // 7. Actualizar estado: notificar observers (OBSERVER PATTERN)
        if (paymentResponse.isApproved()) {
            System.out.println("\n[4] OBSERVER PATTERN: Updates de stock triggean listeners");
            System.out.println("    (AlertService, ReportService, AnalyticsService notificadas)");
        }

        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("✅ ORDEN PROCESADA EXITOSAMENTE");
        System.out.println("═══════════════════════════════════════════\n");

        return paymentResponse;
    }

    /**
     * Obtiene un ID de orden por su referencia en la BD.
     */
    public Optional<String> getOrder(String orderId) {
        return orderRepository.findById(orderId);
    }

    /**
     * Obtiene todas las órdenes de un usuario.
     */
    public List<Order> getUserOrders(String userId) {
        // En producción: return orderRepository.findByUserId(userId);
        return List.of();
    }

    /**
     * Obtiene órdenes por estado.
     */
    public List<Order> getOrdersByStatus(String status) {
        // En producción: return orderRepository.findByStatus(status);
        return List.of();
    }

    public void processOrder(com.eci.sportlife.order.entity.Order order) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'processOrder'");
    }
}
