package com.eci.sportlife.product.observer;

import com.eci.sportlife.product.entity.Product;

/**
 * OBSERVER PATTERN - Interface ProductObserver
 * 
 * Define el contrato para todos los observadores que reaccionan a cambios
 * en los productos (especialmente cambios de stock).
 * 
 * POR QUÉ ES NECESARIO:
 * - Cuando cambia el stock, múltiples sistemas deben reaccionar:
 *   • AlertService: Enviar notificaciones a clientes
 *   • ReportService: Actualizar reportes de inventario
 *   • AnalyticsService: Registrar evento de bajo stock
 * - Sin Observer, ProductService tendría acoplamiento fuerte con todos ellos
 * - Violación de SRP (Single Responsibility Principle)
 * - Difícil agregar nuevos listeners sin modificar ProductService
 * 
 * BENEFICIOS:
 * ✓ Desacoplamiento: ProductService no conoce listeners concretos
 * ✓ Extensibilidad: Agregar listeners sin tocar ProductService
 * ✓ Reactividad: Cambios se propagan automáticamente
 * ✓ Testabilidad: Mock observers para pruebas
 * 
 * IMPLEMENTADORES:
 * - AlertService (envía alertas a usuarios)
 * - ReportService (actualiza reportes)
 * - AnalyticsService (registra métricas)
 */
public interface ProductObserver {
    
    /**
     * Invocado cuando el stock de un producto cambia.
     * 
     * @param product El producto que cambió
     * @param previousStock Stock anterior
     * @param newStock Stock actual
     */
    void onStockChanged(Product product, int previousStock, int newStock);
    
    /**
     * Obtiene el nombre/ID del observer (para logging).
     */
    String getName();
}
