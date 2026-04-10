package com.eci.sportlife.application.service.impl;

import com.eci.sportlife.domain.entity.Product;
import com.eci.sportlife.domain.entity.Supplier;
import com.eci.sportlife.presentation.dto.product.CreateProductRequest;
import com.eci.sportlife.presentation.dto.product.ProductResponse;
import com.eci.sportlife.repository.jpa.ProductJpaRepository;
import com.eci.sportlife.repository.jpa.SupplierJpaRepository;
import com.eci.sportlife.infrastructure.exception.ResourceNotFoundException;
import com.eci.sportlife.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para ProductService
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {
    
    @Mock
    private ProductJpaRepository productRepository;
    
    @Mock
    private SupplierJpaRepository supplierRepository;
    
    @InjectMocks
    private ProductServiceImpl productService;
    
    private Product product;
    private Supplier supplier;
    private CreateProductRequest request;
    
    @BeforeEach
    void setUp() {
        supplier = Supplier.builder()
                .id(1L)
                .supplierCode("SUP-001")
                .name("Proveedor Test")
                .email("supplier@test.com")
                .phone("1234567890")
                .build();
        
        product = Product.builder()
                .id(1L)
                .productCode("PROD-001")
                .name("Producto Test")
                .description("Descripción Test")
                .price(new BigDecimal("99.99"))
                .stock(10)
                .category("Categoría Test")
                .supplier(supplier)
                .status(Product.ProductStatus.ACTIVE)
                .build();
        
        request = CreateProductRequest.builder()
                .productCode("PROD-002")
                .name("Nuevo Producto")
                .description("Descripción Nueva")
                .price(new BigDecimal("149.99"))
                .stock(20)
                .category("Nueva Categoría")
                .supplierId(1L)
                .build();
    }
    
    @Test
    void createProduct_Success() {
        // Arrange
        when(productRepository.findByProductCode(request.getProductCode()))
                .thenReturn(Optional.empty());
        when(supplierRepository.findById(request.getSupplierId()))
                .thenReturn(Optional.of(supplier));
        when(productRepository.save(any(Product.class)))
                .thenReturn(product);
        
        // Act
        ProductResponse response = productService.createProduct(request);
        
        // Assert
        assertNotNull(response);
        assertEquals(product.getId(), response.getId());
        verify(productRepository, times(1)).save(any(Product.class));
    }
    
    @Test
    void createProduct_DuplicateCode_ThrowsException() {
        // Arrange
        when(productRepository.findByProductCode(request.getProductCode()))
                .thenReturn(Optional.of(product));
        
        // Act & Assert
        assertThrows(BusinessException.class, () -> productService.createProduct(request));
    }
    
    @Test
    void createProduct_SupplierNotFound_ThrowsException() {
        // Arrange
        when(productRepository.findByProductCode(request.getProductCode()))
                .thenReturn(Optional.empty());
        when(supplierRepository.findById(request.getSupplierId()))
                .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> productService.createProduct(request));
    }
    
    @Test
    void getProduct_Success() {
        // Arrange
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        
        // Act
        ProductResponse response = productService.getProduct(1L);
        
        // Assert
        assertNotNull(response);
        assertEquals(product.getId(), response.getId());
    }
    
    @Test
    void getProduct_NotFound_ThrowsException() {
        // Arrange
        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> productService.getProduct(999L));
    }
    
    @Test
    void decreaseStock_Success() {
        // Arrange
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        
        // Act
        productService.decreaseStock(1L, 5);
        
        // Assert
        assertEquals(5, product.getStock());
        verify(productRepository, times(1)).save(product);
    }
    
    @Test
    void decreaseStock_InsufficientStock_ThrowsException() {
        // Arrange
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        
        // Act & Assert
        assertThrows(BusinessException.class, () -> productService.decreaseStock(1L, 50));
    }
}
