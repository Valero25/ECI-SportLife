package com.eci.sportlife.persistence.repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * ProductRepository - Abstrae la persistencia de productos.
 * 
 * Ejemplo de implementación podría ser:
 * @Repository
 * public interface ProductRepository extends JpaRepository<Product, String> {
 *     @Query("SELECT p FROM Product p WHERE p.category = :category AND p.status = 'ACTIVE'")
 *     List<Product> findByCategory(@Param("category") String category);
 *     ...
 * }
 */
public interface ProductRepository extends GenericRepository<String, String> {
    
    /**
     * Busca productos por categoría.
     */
    List<String> findByCategory(String category);

    /**
     * Busca productos activos con stock disponible.
     */
    List<String> findActiveWithStock();

    /**
     * Busca productos por rango de precio.
     */
    List<String> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Busca productos con stock bajo (para alertas).
     */
    List<String> findLowStockProducts(int threshold);

    /**
     * Busca por nombre (búsqueda LIKE).
     */
    List<String> findByNameContaining(String name);

    /**
     * Obtiene los productos más vendidos.
     */
    List<String> findBestsellers(int limit);
}

// Clase auxiliar para ejemplo
class ProductEntity {
    public String id;
    public String name;
    public String description;
    public String category;
    public BigDecimal price;
    public int stock;
    public String status;
}
