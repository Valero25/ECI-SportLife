package com.eci.sportlife;

import com.eci.sportlife.order.builder.OrderBuilder;
import com.eci.sportlife.order.entity.Order;
import com.eci.sportlife.order.service.OrderService;
import com.eci.sportlife.payment.PaymentMethod;
import com.eci.sportlife.payment.factory.PaymentFactory;
import com.eci.sportlife.payment.strategy.PaymentStrategy;
import com.eci.sportlife.persistence.repository.OrderRepository;
import com.eci.sportlife.product.entity.Product;
import com.eci.sportlife.product.observer.AlertService;
import com.eci.sportlife.product.observer.AnalyticsService;
import com.eci.sportlife.product.observer.ReportService;
import com.eci.sportlife.product.service.ProductService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DEMO - Todos los Patrones de Software en Acción
 * 
 * Este programa demuestra cómo los 5 patrones trabajan juntos
 * en un flujo real de compra en SportLife.
 * 
 * PATRONES DEMOSTRADORES:
 * ✓ FACTORY PATTERN - PaymentFactory
 * ✓ BUILDER PATTERN - OrderBuilder
 * ✓ OBSERVER PATTERN - ProductObserver
 * ✓ REPOSITORY PATTERN - OrderRepository (mock)
 * ✓ STRATEGY PATTERN - PaymentStrategy
 */
public class SoftwarePatternsDemo {
    
    public static void main(String[] args) {
        System.out.println("\n");
        System.out.println("╔═════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║              DEMO: PATRONES DE SOFTWARE EN SPORTLIFE                      ║");
        System.out.println("║                                                                           ║");
        System.out.println("║ Patrones: Factory, Builder, Observer, Repository, Strategy                ║");
        System.out.println("╚═════════════════════════════════════════════════════════════════════════════╝\n");

        // ════════════════════════════════════════════════════════════════
        // PATRÓN 1: OBSERVER PATTERN - Configurar listeners
        // ════════════════════════════════════════════════════════════════
        System.out.println("╭─ PATRÓN 1: OBSERVER PATTERN ─────────────────────────────────────────────╮");
        System.out.println("│ Los observadores reaccionan cuando el stock cambia                        │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯\n");
        
        ProductService productService = new ProductService();
        productService.subscribe(new AlertService());
        productService.subscribe(new ReportService());
        productService.subscribe(new AnalyticsService());

        // ════════════════════════════════════════════════════════════════
        // PATRÓN 2: BUILDER PATTERN - Construir orden validada
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╭─ PATRÓN 2: BUILDER PATTERN ──────────────────────────────────────────────╮");
        System.out.println("│ Construcción fluida y validada de órdenes complejas                      │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯\n");

        Order order = new OrderBuilder()
                .userId("user-123")
                .addItem("prod-001", "Nike Air Zoom", 2, new BigDecimal("180000"))
                .addItem("prod-002", "Adidas Ultra Boost", 1, new BigDecimal("220000"))
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .discountCode("SUMMER20")
                .discountAmount(new BigDecimal("50000"))
                .shippingAddress("Calle 123 #45-67, Bogotá, Colombia")
                .notes("Favor entregar en horario de 9 AM a 6 PM")
                .metadata("source", "web")
                .metadata("device", "desktop")
                .build();

        System.out.println("✓ Orden construida y validada:");
        System.out.println("  - Items: " + order.getItems().size());
        System.out.println("  - Total: $" + order.getTotalAmount());
        System.out.println("  - Descuento: $" + order.getDiscountAmount());
        System.out.println("  - Método de pago: " + order.getPaymentMethod().getDescription());

        // ════════════════════════════════════════════════════════════════
        // PATRÓN 3: FACTORY PATTERN - Crear estrategia de pago
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╭─ PATRÓN 3: FACTORY PATTERN ──────────────────────────────────────────────╮");
        System.out.println("│ Factory crea la estrategia correcta sin que OrderService lo sepa         │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯\n");

        PaymentFactory factory = new PaymentFactory();
        
        System.out.println("Demostrando Factory con diferentes métodos de pago:\n");
        for (PaymentMethod method : PaymentMethod.values()) {
            if (method != PaymentMethod.NEQUI) { // NEQUI no implementado aún
                try {
                    PaymentStrategy strategy = factory.createStrategy(method);
                    System.out.println("✓ " + method + " → " + strategy.getClass().getSimpleName());
                } catch (UnsupportedOperationException e) {
                    System.out.println("⏳ " + method + " → Pendiente de implementación");
                }
            }
        }

        // ════════════════════════════════════════════════════════════════
        // PATRÓN 4: STRATEGY PATTERN - Procesar pago con estrategia
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╭─ PATRÓN 4: STRATEGY PATTERN ─────────────────────────────────────────────╮");
        System.out.println("│ Cada método de pago usa su propia estrategia                             │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯\n");

        // ════════════════════════════════════════════════════════════════
        // PATRÓN 5: REPOSITORY PATTERN - Persistencia abstracta
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╭─ PATRÓN 5: REPOSITORY PATTERN ───────────────────────────────────────────╮");
        System.out.println("│ Repository abstrae la persistencia (BD, API, archivos, etc)             │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯\n");

        // Crear mock repository
        OrderRepository mockRepository = new MockOrderRepository();

        // ════════════════════════════════════════════════════════════════
        // FLUJO COMPLETO: INTEGRACIÓN DE TODOS LOS PATRONES
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╭─ FLUJO COMPLETO: TODOS LOS PATRONES INTEGRADOS ────────────────────────╮");
        System.out.println("│ Simulando un flujo de compra real                                        │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯");

        OrderService orderService = new OrderService(mockRepository);
        orderService.processOrder(order);

        // ════════════════════════════════════════════════════════════════
        // DEMO ADICIONAL: Ver Observer en acción
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╭─ DEMO ADICIONAL: OBSERVER EN ACCIÓN ──────────────────────────────────────╮");
        System.out.println("│ Cambios de stock notificando a todos los listeners                      │");
        System.out.println("╰────────────────────────────────────────────────────────────────────────────╯");

        Product testProduct = new Product(
            "prod-test",
            "Zapatilla de prueba",
            "Para demostración del patrón Observer",
            "running",
            new BigDecimal("150000"),
            5
        );

        System.out.println("\nCambiando stock del producto...");
        productService.updateStock(testProduct, 0);

        // ════════════════════════════════════════════════════════════════
        // RESUMEN FINAL
        // ════════════════════════════════════════════════════════════════
        System.out.println("\n╔═════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                         RESUMEN DE PATRONES                              ║");
        System.out.println("╠═════════════════════════════════════════════════════════════════════════════╣");
        System.out.println("║                                                                           ║");
        System.out.println("║ 1. FACTORY PATTERN                                                        ║");
        System.out.println("║    ✓ PaymentFactory crea estrategias sin acoplamiento                    ║");
        System.out.println("║    ✓ Fácil agregar nuevos tipos de pago                                  ║");
        System.out.println("║                                                                           ║");
        System.out.println("║ 2. BUILDER PATTERN                                                        ║");
        System.out.println("║    ✓ OrderBuilder valida mientras construye                              ║");
        System.out.println("║    ✓ Código limpio y legible                                              ║");
        System.out.println("║                                                                           ║");
        System.out.println("║ 3. OBSERVER PATTERN                                                       ║");
        System.out.println("║    ✓ Cambios de stock notifican a múltiples listeners                     ║");
        System.out.println("║    ✓ Bajo acoplamiento entre servicios                                    ║");
        System.out.println("║                                                                           ║");
        System.out.println("║ 4. REPOSITORY PATTERN                                                     ║");
        System.out.println("║    ✓ Services no conocen detalles de persistencia                        ║");
        System.out.println("║    ✓ Fácil cambiar de BD sin afectar lógica                              ║");
        System.out.println("║                                                                           ║");
        System.out.println("║ 5. STRATEGY PATTERN                                                       ║");
        System.out.println("║    ✓ Cada tipo de pago usa su propia estrategia                          ║");
        System.out.println("║    ✓ Algoritmos intercambiables en runtime                                ║");
        System.out.println("║                                                                           ║");
        System.out.println("╚═════════════════════════════════════════════════════════════════════════════╝\n");
    }

    /**
     * Mock implementation of OrderRepository para la demo.
     * Almacena órdenes como String IDs con metadata simulada.
     */
    static class MockOrderRepository implements OrderRepository {
        private Map<String, String> database = new HashMap<>();

        @Override
        public String save(String entity) {
            String orderId = "ORD-" + System.currentTimeMillis();
            database.put(orderId, entity);
            System.out.println("✓ [Mock BD] Orden guardada: " + orderId);
            return orderId;
        }

        @Override
        public Optional<String> findById(String id) {
            return Optional.ofNullable(database.get(id));
        }

        @Override
        public List<String> findAll() {
            return new ArrayList<>(database.values());
        }

        @Override
        public List<String> findAll(int page, int size) {
            return findAll();
        }

        @Override
        public String update(String entity) {
            return entity;
        }

        @Override
        public void deleteById(String id) {
            database.remove(id);
        }

        @Override
        public void delete(String entity) {}

        @Override
        public long count() {
            return database.size();
        }

        @Override
        public boolean existsById(String id) {
            return database.containsKey(id);
        }

        @Override
        public List<String> findByUserId(String userId) {
            return findAll();
        }

        @Override
        public List<String> findByStatus(String status) {
            return findAll();
        }

        @Override
        public List<String> findBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
            return findAll();
        }

        @Override
        public List<String> findPendingOrders() {
            return findAll();
        }

        @Override
        public Optional<String> findByPaymentReference(String reference) {
            return Optional.empty();
        }

        @Override
        public double getTotalSalesInPeriod(LocalDateTime startDate, LocalDateTime endDate) {
            return 0;
        }
    }
}
