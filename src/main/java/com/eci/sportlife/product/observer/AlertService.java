package com.eci.sportlife.product.observer;

import com.eci.sportlife.product.entity.Product;
import java.time.LocalDateTime;

/**
 * Implementación de ProductObserver para AlertService.
 * 
 * Responsabilidad: Notificar a usuarios suscritos cuando el stock cambia.
 * En particular:
 * - Avisar cuando un producto está nuevamente disponible
 * - Alertar sobre bajo stock en productos populares
 * 
 * Ejemplo: Si un cliente tiene alertas activadas para "Nike Air Zoom",
 * y vuelve a estar en stock, le enviamos notificación.
 */
public class AlertService implements ProductObserver {
    
    private static final String NAME = "AlertService";
    private static final int LOW_STOCK_THRESHOLD = 5;

    @Override
    public void onStockChanged(Product product, int previousStock, int newStock) {
        // Caso 1: Producto vuelve a estar disponible
        if (previousStock == 0 && newStock > 0) {
            notifyBackInStock(product);
        }

        // Caso 2: Stock bajo (importante en productos populares)
        if (newStock > 0 && newStock <= LOW_STOCK_THRESHOLD && previousStock > LOW_STOCK_THRESHOLD) {
            notifyLowStock(product, newStock);
        }

        // Caso 3: Stock agotado
        if (newStock == 0 && previousStock > 0) {
            notifyOutOfStock(product);
        }

        logStockChange(product, previousStock, newStock);
    }

    @Override
    public String getName() {
        return NAME;
    }

    private void notifyBackInStock(Product product) {
        System.out.println("[" + NAME + "] 🔔 ENVIANDO NOTIFICACIONES: producto '" + product.getName() + 
                           "' está nuevamente en stock!");
        // En producción:
        // - Consultar usuarios que tienen alertas activadas para este producto
        // - Enviar notificaciones por email, push, SMS
        // - Guardar registro en BD para auditoría
    }

    private void notifyLowStock(Product product, int currentStock) {
        System.out.println("[" + NAME + "] ⚠️ ALERTA BAJO STOCK: '" + product.getName() + 
                           "' quedan solo " + currentStock + " unidades");
        // En producción:
        // - Notificar a administradores
        // - Sugerir reorden automático
    }

    private void notifyOutOfStock(Product product) {
        System.out.println("[" + NAME + "] ❌ AGOTADO: '" + product.getName() + 
                           "' ya no tiene stock disponible");
        // En producción:
        // - Actualizar estado en BD
        // - Remover de búsqueda de productos disponibles
    }

    private void logStockChange(Product product, int previousStock, int newStock) {
        String change = newStock > previousStock ? "INCREMENTO" : "DECREASE";
        System.out.println(String.format(
            "[%s] LOG: %s | Producto: %s | Anterior: %d | Actual: %d | Timestamp: %s",
            NAME, change, product.getName(), previousStock, newStock, LocalDateTime.now()
        ));
    }
}
