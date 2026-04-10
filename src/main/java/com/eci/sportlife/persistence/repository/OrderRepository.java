package com.eci.sportlife.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * OrderRepository - Abstrae la persistencia de órdenes.
 */
public interface OrderRepository extends GenericRepository<String, String> {
    
    /**
     * Busca todas las órdenes de un usuario.
     */
    List<String> findByUserId(String userId);

    /**
     * Busca órdenes por estado (PENDING, APPROVED, etc).
     */
    List<String> findByStatus(String status);

    /**
     * Busca órdenes dentro de un rango de fechas (para reportes).
     */
    List<String> findBetweenDates(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Obtiene órdenes pendientes de pago.
     */
    List<String> findPendingOrders();

    /**
     * Busca una orden por su referencia de pago.
     */
    Optional<String> findByPaymentReference(String reference);

    /**
     * Obtiene el total de ventas en un período (para analytics).
     */
    double getTotalSalesInPeriod(LocalDateTime startDate, LocalDateTime endDate);
}
