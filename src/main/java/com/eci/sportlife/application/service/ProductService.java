package com.eci.sportlife.application.service;

import com.eci.sportlife.presentation.dto.product.CreateProductRequest;
import com.eci.sportlife.presentation.dto.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Servicio de productos
 */
public interface ProductService {
    
    ProductResponse createProduct(CreateProductRequest request);
    
    ProductResponse updateProduct(Long id, CreateProductRequest request);
    
    void deleteProduct(Long id);
    
    ProductResponse getProduct(Long id);
    
    Page<ProductResponse> getAllProducts(Pageable pageable);
    
    Page<ProductResponse> getProductsByCategory(String category, Pageable pageable);
    
    Page<ProductResponse> searchProducts(String keyword, Pageable pageable);
    
    Page<ProductResponse> getLowStockProducts(Pageable pageable);
    
    void decreaseStock(Long productId, Integer quantity);
    
    void increaseStock(Long productId, Integer quantity);
}
