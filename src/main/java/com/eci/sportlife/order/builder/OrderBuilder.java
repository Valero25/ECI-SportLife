package com.eci.sportlife.order.builder;

import com.eci.sportlife.order.entity.Order;
import com.eci.sportlife.payment.PaymentMethod;

import java.math.BigDecimal;
import java.util.*;

/**
 * BUILDER PATTERN - OrderBuilder
 * 
 * Simplifica la creación de órdenes complejas con muchos atributos opcionales.
 * 
 * POR QUÉ ES NECESARIO:
 * - Una Order tiene ~10 atributos, algunos opcionales
 * - Constructor con múltiples parámetros sería ilegible
 * - Builder garantiza que solo se cree con estado válido
 * - Código autodocumentado y mantenible
 * 
 * EJEMPLO DE USO:
 * 
 *    Order order = new OrderBuilder()
 *        .userId("user-123")
 *        .addItem(new Order.OrderItem("prod-1", "Nike Air", 2, new BigDecimal("180000")))
 *        .paymentMethod(PaymentMethod.CREDIT_CARD)
 *        .discountCode("SUMMER20")
 *        .discountAmount(new BigDecimal("50000"))
 *        .shippingAddress("Calle 123 #45-67, Bogotá")
 *        .notes("Entrega rápida si es posible")
 *        .metadata("source", "web")
 *        .metadata("referrer", "google")
 *        .build(); // Validación aquí
 * 
 * BENEFICIOS:
 * ✓ Validación completa en build()
 * ✓ Código legible con método fluido
 * ✓ Atributos opcionales sin confusión
 * ✓ Fácil de probar y mockear
 */
public class OrderBuilder {
    
    private String userId;
    private List<Order.OrderItem> items = new ArrayList<>();
    private PaymentMethod paymentMethod;
    private BigDecimal totalAmount;
    private String discountCode;
    private BigDecimal discountAmount;
    private String shippingAddress;
    private String notes;
    private Map<String, String> metadata = new HashMap<>();

    public OrderBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public OrderBuilder items(List<Order.OrderItem> items) {
        this.items = new ArrayList<>(items);
        return this;
    }

    public OrderBuilder addItem(Order.OrderItem item) {
        this.items.add(item);
        return this;
    }

    public OrderBuilder addItem(String productId, String productName, int quantity, BigDecimal unitPrice) {
        this.items.add(new Order.OrderItem(productId, productName, quantity, unitPrice));
        return this;
    }

    public OrderBuilder paymentMethod(PaymentMethod method) {
        this.paymentMethod = method;
        return this;
    }

    public OrderBuilder totalAmount(BigDecimal amount) {
        this.totalAmount = amount;
        return this;
    }

    public OrderBuilder discountCode(String code) {
        this.discountCode = code;
        return this;
    }

    public OrderBuilder discountAmount(BigDecimal amount) {
        this.discountAmount = amount;
        return this;
    }

    public OrderBuilder shippingAddress(String address) {
        this.shippingAddress = address;
        return this;
    }

    public OrderBuilder notes(String notes) {
        this.notes = notes;
        return this;
    }

    public OrderBuilder metadata(String key, String value) {
        this.metadata.put(key, value);
        return this;
    }

    /**
     * Construye la Order con validación completa.
     * Todos los errores se reportan ANTES de crear la orden.
     * 
     * @return Order válida e inmutable
     * @throws IllegalArgumentException si faltan datos requeridos
     */
    public Order build() {
        validateRequiredFields();
        validateItemsNotEmpty();
        validateDiscountAmount();
        return new Order(new Order.Builder()
                .userId(userId)
                .items(items)
                .paymentMethod(paymentMethod)
                .totalAmount(totalAmount)
                .discountCode(discountCode)
                .discountAmount(discountAmount)
                .shippingAddress(shippingAddress)
                .notes(notes));
    }

    // Validaciones
    private void validateRequiredFields() {
        StringBuilder errors = new StringBuilder();

        if (userId == null || userId.isEmpty()) {
            errors.append("- userId es obligatorio\n");
        }

        if (paymentMethod == null) {
            errors.append("- paymentMethod es obligatorio\n");
        }

        if (shippingAddress == null || shippingAddress.isEmpty()) {
            errors.append("- shippingAddress es obligatorio\n");
        }

        if (errors.length() > 0) {
            throw new IllegalArgumentException("Errores en Order:\n" + errors.toString());
        }
    }

    private void validateItemsNotEmpty() {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("ItemsError: La orden debe tener al menos 1 item");
        }

        for (Order.OrderItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException(
                    String.format("ItemError: Cantidad debe ser > 0 para producto %s", item.getProductName())
                );
            }
            if (item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                    String.format("PriceError: Precio debe ser > 0 para producto %s", item.getProductName())
                );
            }
        }
    }

    private void validateDiscountAmount() {
        if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("DiscountError: El descuento no puede ser negativo");
        }

        if (discountCode != null && !discountCode.isEmpty()) {
            if (discountAmount == null || discountAmount.compareTo(BigDecimal.ZERO) == 0) {
                throw new IllegalArgumentException("DiscountError: Si hay código debe haber descuento > 0");
            }
        }
    }

    @Override
    public String toString() {
        return "OrderBuilder{" +
                "userId='" + userId + '\'' +
                ", itemsCount=" + items.size() +
                ", paymentMethod=" + paymentMethod +
                ", discountCode='" + discountCode + '\'' +
                '}';
    }
}
