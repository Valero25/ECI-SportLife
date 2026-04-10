package com.eci.sportlife.order.entity;

import com.eci.sportlife.payment.PaymentMethod;
import com.eci.sportlife.payment.PaymentResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Entidad Order - Representa una orden de compra en el sistema.
 * 
 * IMPORTANTE: Esta clase es INMUTABLE después de su creación.
 * Solo el OrderBuilder puede crear instancias mediante el patrón Builder.
 * 
 * Para crear una Order, usa OrderBuilder:
 * 
 *    Order order = new OrderBuilder()
 *        .user(user)
 *        .items(items)
 *        .paymentMethod(PaymentMethod.CREDIT_CARD)
 *        .build();
 */
public class Order {
    
    public enum OrderStatus {
        PENDING("Pendiente de pago"),
        PAYMENT_PROCESSING("Procesando pago"),
        APPROVED("Pago aprobado"),
        PAYMENT_FAILED("Pago rechazado"),
        SHIPPED("Enviado"),
        DELIVERED("Entregado"),
        CANCELLED("Cancelado");

        private final String description;

        OrderStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private final PaymentMethod paymentMethod;
    private final BigDecimal totalAmount;
    private final String discountCode;
    private final BigDecimal discountAmount;
    private final String shippingAddress;
    private final String notes;
    private final Map<String, String> metadata;
    private OrderStatus status;
    private PaymentResponse paymentResponse;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor público para OrderBuilder
    public Order(Builder builder) {
        this.id = builder.id != null ? builder.id : UUID.randomUUID().toString();
        this.userId = builder.userId;
        this.items = Collections.unmodifiableList(new ArrayList<>(builder.items));
        this.paymentMethod = builder.paymentMethod;
        this.totalAmount = builder.totalAmount != null ? builder.totalAmount : calculateTotal(builder.items);
        this.discountCode = builder.discountCode;
        this.discountAmount = builder.discountAmount != null ? builder.discountAmount : BigDecimal.ZERO;
        this.shippingAddress = builder.shippingAddress;
        this.notes = builder.notes;
        this.metadata = Collections.unmodifiableMap(new HashMap<>(builder.metadata));
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Métodos para cambiar estado (SOLO estos permiten cambios tras creación)
    public void updateStatus(OrderStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public void setPaymentResponse(PaymentResponse response) {
        this.paymentResponse = response;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters (inmutables)
    public String getId() { return id; }
    public String getUserId() { return userId; }
    public List<OrderItem> getItems() { return items; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getDiscountCode() { return discountCode; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public String getNotes() { return notes; }
    public Map<String, String> getMetadata() { return metadata; }
    public OrderStatus getStatus() { return status; }
    public PaymentResponse getPaymentResponse() { return paymentResponse; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public boolean isApproved() {
        return status == OrderStatus.APPROVED;
    }

    public boolean isPaymentFailed() {
        return status == OrderStatus.PAYMENT_FAILED;
    }

    private static BigDecimal calculateTotal(List<OrderItem> items) {
        return items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", itemsCount=" + items.size() +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }

    // Inner class para items de la orden
    public static class OrderItem {
        private final String productId;
        private final String productName;
        private final int quantity;
        private final BigDecimal unitPrice;

        public OrderItem(String productId, String productName, int quantity, BigDecimal unitPrice) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public String getProductId() { return productId; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
    }

    // Builder utiliza esta clase interna
    public static class Builder {
        String id;
        String userId;
        List<OrderItem> items = new ArrayList<>();
        PaymentMethod paymentMethod;
        BigDecimal totalAmount;
        String discountCode;
        BigDecimal discountAmount;
        String shippingAddress;
        String notes;
        Map<String, String> metadata = new HashMap<>();

        public Builder id(String id) { this.id = id; return this; }
        public Builder userId(String userId) { this.userId = userId; return this; }
        public Builder items(List<OrderItem> items) { this.items = items; return this; }
        public Builder addItem(OrderItem item) { this.items.add(item); return this; }
        public Builder paymentMethod(PaymentMethod method) { this.paymentMethod = method; return this; }
        public Builder totalAmount(BigDecimal amount) { this.totalAmount = amount; return this; }
        public Builder discountCode(String code) { this.discountCode = code; return this; }
        public Builder discountAmount(BigDecimal amount) { this.discountAmount = amount; return this; }
        public Builder shippingAddress(String address) { this.shippingAddress = address; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public Builder metadata(String key, String value) { this.metadata.put(key, value); return this; }
    }
}
