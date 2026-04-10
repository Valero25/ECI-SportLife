package com.eci.sportlife.product.observer;

import com.eci.sportlife.product.entity.Product;
import java.time.LocalDateTime;

/**
 * Implementación de ProductObserver para AnalyticsService.
 * 
 * Responsabilidad: Registrar eventos y métricas para análisis.
 * 
 * Ejemplos de eventos:
 * - Producto se agotó (venta masiva)
 * - Stock se incrementó (reabastecimiento)
 * - Stock en estado crítico (bajo inventario)
 * 
 * Estos eventos se envían a plataformas como:
 * - Google Analytics
 * - Mixpanel
 * - Amplitude
 * - etc.
 */
public class AnalyticsService implements ProductObserver {
    
    private static final String NAME = "AnalyticsService";

    @Override
    public void onStockChanged(Product product, int previousStock, int newStock) {
        // Determinar tipo de evento
        String eventType = determineEventType(previousStock, newStock);
        
        // Registrar evento
        trackEvent(product, eventType, previousStock, newStock);
    }

    @Override
    public String getName() {
        return NAME;
    }

    private String determineEventType(int previousStock, int newStock) {
        if (newStock == 0 && previousStock > 0) {
            return "PRODUCT_OUT_OF_STOCK";
        } else if (previousStock == 0 && newStock > 0) {
            return "PRODUCT_BACK_IN_STOCK";
        } else if (newStock > previousStock) {
            return "STOCK_INCREASED";
        } else {
            return "STOCK_DECREASED";
        }
    }

    private void trackEvent(Product product, String eventType, int previousStock, int newStock) {
        System.out.println("[" + NAME + "] 📊 TRACKING EVENT:");
        System.out.println("   - Event type: " + eventType);
        System.out.println("   - Product: " + product.getName());
        System.out.println("   - Product ID: " + product.getId());
        System.out.println("   - Previous stock: " + previousStock);
        System.out.println("   - New stock: " + newStock);
        System.out.println("   - Price: " + product.getPrice());
        System.out.println("   - Category: " + product.getCategory());
        System.out.println("   - Timestamp: " + LocalDateTime.now());
        
        // En producción, enviaría a la plataforma de analytics:
        // analytics.track({
        //     event: eventType,
        //     properties: {
        //         product_id: product.getId(),
        //         product_name: product.getName(),
        //         product_category: product.getCategory(),
        //         stock_change: newStock - previousStock,
        //         price: product.getPrice()
        //     }
        // })
    }
}
