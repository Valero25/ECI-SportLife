package com.eci.sportlife.application.service.impl;

import com.eci.sportlife.application.service.ProductService;
import com.eci.sportlife.domain.entity.Product;
import com.eci.sportlife.domain.entity.Supplier;
import com.eci.sportlife.presentation.dto.product.CreateProductRequest;
import com.eci.sportlife.presentation.dto.product.ProductResponse;
import com.eci.sportlife.repository.jpa.ProductJpaRepository;
import com.eci.sportlife.repository.jpa.SupplierJpaRepository;
import com.eci.sportlife.infrastructure.exception.ResourceNotFoundException;
import com.eci.sportlife.infrastructure.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio de productos
 */
@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {
    
    private final ProductJpaRepository productRepository;
    private final SupplierJpaRepository supplierRepository;

    @Override
    public ProductResponse createProduct(CreateProductRequest request) {
        log.info("Creando nuevo producto: {}", request.getProductCode());
        
        // Validación de negocio
        if (productRepository.findByProductCode(request.getProductCode()).isPresent()) {
            throw new BusinessException("El código de producto ya existe");
        }
        
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado"));
        
        Product product = Product.builder()
                .productCode(request.getProductCode())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .supplier(supplier)
                .status(Product.ProductStatus.ACTIVE)
                .build();
        
        Product saved = productRepository.save(product);
        log.info("Producto creado exitosamente: {}", saved.getId());
        
        return mapToResponse(saved);
    }

    @Override
    public ProductResponse updateProduct(Long id, CreateProductRequest request) {
        log.info("Actualizando producto: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        
        Product updated = productRepository.save(product);
        log.info("Producto actualizado: {}", id);
        
        return mapToResponse(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("Eliminando producto: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        
        product.setStatus(Product.ProductStatus.DISCONTINUED);
        productRepository.save(product);
        log.info("Producto eliminado: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        return mapToResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAllActive(pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategory(category, pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchByName(keyword, pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getLowStockProducts(Pageable pageable) {
        return productRepository.findLowStockProducts(pageable).map(this::mapToResponse);
    }

    @Override
    public void decreaseStock(Long productId, Integer quantity) {
        log.info("Reduciendo stock del producto: {} cantidad: {}", productId, quantity);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        
        if (product.getStock() < quantity) {
            throw new BusinessException("Stock insuficiente para el producto: " + product.getName());
        }
        
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
    }

    @Override
    public void increaseStock(Long productId, Integer quantity) {
        log.info("Aumentando stock del producto: {} cantidad: {}", productId, quantity);
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        
        product.setStock(product.getStock() + quantity);
        productRepository.save(product);
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .productCode(product.getProductCode())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .status(product.getStatus().name())
                .supplierName(product.getSupplier() != null ? product.getSupplier().getName() : null)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
