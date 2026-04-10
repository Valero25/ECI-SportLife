package com.eci.sportlife.product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Entidad Product - Representa un producto en el catálogo.
 */
public class Product {
    
    public enum ProductStatus {
        ACTIVE("Activo"),
        INACTIVE("Inactivo"),
        DISCONTINUED("Descontinuado");

        private final String description;

        ProductStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final BigDecimal price;
    private int stock;
    private ProductStatus status;
    private List<String> images;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Product(String id, String name, String description, String category, BigDecimal price, int stock) {
        this.id = id != null ? id : UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.status = ProductStatus.ACTIVE;
        this.images = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public ProductStatus getStatus() { return status; }
    public List<String> getImages() { return new ArrayList<>(images); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters
    public void setStock(int stock) {
        this.stock = stock;
        this.updatedAt = LocalDateTime.now();
    }

    public void setStatus(ProductStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public void addImage(String imageUrl) {
        this.images.add(imageUrl);
    }

    public boolean hasEnoughStock(int quantity) {
        return stock >= quantity;
    }

    public boolean isPriceValid() {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", status=" + status +
                '}';
    }
}
