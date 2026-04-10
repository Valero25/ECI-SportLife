package com.eci.sportlife.product.observer;

import com.eci.sportlife.product.entity.Product;
import java.time.LocalDateTime;

/**
 * Implementación de ProductObserver para ReportService.
 * 
 * Responsabilidad: Mantener reportes y estadísticas sobre cambios de stock.
 * Datos recopilados:
 * - Histórico de cambios de stock
 * - Productos más y menos vendidos
 * - Tendencias de inventario
 * 
 * Estos reportes se usan para:
 * - Dashboard de gerentes
 * - Análisis de tendencias
 * - Predicción de demanda
 */
public class ReportService implements ProductObserver {
    
    private static final String NAME = "ReportService";

    @Override
    public void onStockChanged(Product product, int previousStock, int newStock) {
        // Registrar cambio de stock en una tabla de auditoría
        recordStockChange(product, previousStock, newStock);
        
        // Actualizar estadísticas
        updateInventoryStats(product, newStock);
        
        // Generar alertas si es necesario
        analyzeStockTrends(product, previousStock, newStock);
    }

    @Override
    public String getName() {
        return NAME;
    }

    private void recordStockChange(Product product, int previousStock, int newStock) {
        System.out.println("[" + NAME + "] 📝 REGISTRANDO cambio de stock:");
        System.out.println("   - Producto: " + product.getName());
        System.out.println("   - Stock anterior: " + previousStock);
        System.out.println("   - Stock actual: " + newStock);
        System.out.println("   - Diferencia: " + (newStock - previousStock));
        System.out.println("   - Timestamp: " + LocalDateTime.now());
        
        // En producción:
        // INSERT INTO stock_history (product_id, previous_stock, new_stock, timestamp, reason)
        // VALUES (?, ?, ?, ?, ?)
    }

    private void updateInventoryStats(Product product, int currentStock) {
        // Actualizar métricas en BD
        System.out.println("[" + NAME + "] 📊 ACTUALIZANDO estadísticas de inventario para: " + product.getName());
        
        // En producción:
        // UPDATE product_stats SET 
        //   last_stock = current_stock,
        //   last_updated = NOW(),
        //   total_stock_movements = total_stock_movements + 1
        // WHERE product_id = ?
    }

    private void analyzeStockTrends(Product product, int previousStock, int newStock) {
        if (previousStock > 0 && newStock == 0) {
            System.out.println("[" + NAME + "] 📈 ALERTA REPORTES: Producto '" + product.getName() + 
                               "' se agotó. Posible bestseller o alta demanda.");
        } else if (previousStock < 10 && newStock >= 10) {
            System.out.println("[" + NAME + "] 📈 REABASTECIMIENTO: Se repone stock de '" + product.getName() + "'");
        }
    }
}
