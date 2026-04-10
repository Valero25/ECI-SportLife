package com.eci.sportlife.product.service;

import com.eci.sportlife.product.entity.Product;
import com.eci.sportlife.product.observer.ProductObserver;
import java.util.*;

/**
 * ProductService - Orquesta la lógica de negocio de productos.
 * 
 * Implementa el patrón OBSERVER:
 * - Mantiene lista de observadores (listeners)
 * - Notifica a todos cuando el stock cambia
 * - Desacoplado de observadores concretos
 * 
 * Beneficios:
 * ✓ ProductService no conoce AlertService, ReportService, AnalyticsService
 * ✓ Fácil agregar nuevos listeners
 * ✓ Alta cohesión, bajo acoplamiento
 */
public class ProductService {
    
    private List<ProductObserver> observers = new ArrayList<>();

    /**
     * Registra un observador para recibir notificaciones.
     */
    public void subscribe(ProductObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("✓ Observer '" + observer.getName() + "' suscrito a ProductService");
        }
    }

    /**
     * Desuscribe un observador.
     */
    public void unsubscribe(ProductObserver observer) {
        if (observers.remove(observer)) {
            System.out.println("✓ Observer '" + observer.getName() + "' desuscrito de ProductService");
        }
    }

    /**
     * Obtiene todos los observadores registrados (para testing).
     */
    public List<ProductObserver> getObservers() {
        return new ArrayList<>(observers);
    }

    /**
     * Actualiza el stock de un producto y notifica a todos los observadores.
     * 
     * Este es el método clave que demuestra el patrón Observer:
     * - Cambía el stock
     * - Notifica a TODOS los listeners
     * - Los listeners pueden ser AlertService, ReportService, Analytics, etc.
     */
    public void updateStock(Product product, int newStock) {
        if (product == null) {
            throw new IllegalArgumentException("Product no puede ser nulo");
        }

        int previousStock = product.getStock();
        
        // Validar que la cantidad sea válida
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock no puede ser negativo");
        }

        // Cambiar el stock
        product.setStock(newStock);
        System.out.println("\n[ProductService] Actualizando stock de '" + product.getName() + 
                           "': " + previousStock + " → " + newStock);

        // NOTIFY ALL OBSERVERS (Patrón Observer)
        notifyObservers(product, previousStock, newStock);
    }

    /**
     * Reduce el stock (útil cuando se realiza una compra).
     */
    public void decreaseStock(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Cantidad debe ser > 0");
        }

        if (!product.hasEnoughStock(quantity)) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + 
                                             product.getStock() + ", Solicitado: " + quantity);
        }

        updateStock(product, product.getStock() - quantity);
    }

    /**
     * Aumenta el stock (útil para reabastecimiento).
     */
    public void increaseStock(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Cantidad debe ser > 0");
        }

        updateStock(product, product.getStock() + quantity);
    }

    /**
     * Notifica a todos los observadores sobre el cambio de stock.
     * Este es el corazón del patrón Observer.
     */
    private void notifyObservers(Product product, int previousStock, int newStock) {
        System.out.println("\n🔔 NOTIFICANDO a " + observers.size() + " observadores:");
        System.out.println("=" .repeat(60));
        
        for (ProductObserver observer : observers) {
            try {
                observer.onStockChanged(product, previousStock, newStock);
            } catch (Exception e) {
                System.err.println("❌ Error en observer " + observer.getName() + ": " + e.getMessage());
            }
        }
        
        System.out.println("=" .repeat(60) + "\n");
    }

    /**
     * Demo del patrón Observer con ejemplo práctico.
     */
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║ DEMO: OBSERVER PATTERN - ProductService                  ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        // 1. Crear el servicio
        ProductService productService = new ProductService();

        // 2. Crear observadores (listeners)
        ProductObserver alertService = new com.eci.sportlife.product.observer.AlertService();
        ProductObserver reportService = new com.eci.sportlife.product.observer.ReportService();
        ProductObserver analyticsService = new com.eci.sportlife.product.observer.AnalyticsService();

        // 3. Suscribir observadores
        productService.subscribe(alertService);
        productService.subscribe(reportService);
        productService.subscribe(analyticsService);

        // 4. Crear producto
        Product nikeAir = new Product(
            "prod-001",
            "Nike Air Zoom",
            "Zapatilla para running de alto rendimiento",
            "running",
            new java.math.BigDecimal("180000"),
            0  // Sin stock inicialmente
        );

        System.out.println("\n📌 ESCENARIO 1: Producto vuelve a estar disponible\n");
        productService.updateStock(nikeAir, 10); // De 0 a 10

        System.out.println("📌 ESCENARIO 2: Stock se vuelve bajo\n");
        productService.updateStock(nikeAir, 3);  // De 10 a 3

        System.out.println("📌 ESCENARIO 3: Producto se agota\n");
        productService.updateStock(nikeAir, 0);  // De 3 a 0

        System.out.println("📌 ESCENARIO 4: Reabastecimiento\n");
        productService.updateStock(nikeAir, 25); // De 0 a 25

        System.out.println("\n✓ Demo completada. Todos los observadores fueron notificados.");
    }
}
