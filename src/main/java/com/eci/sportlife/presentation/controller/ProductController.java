package com.eci.sportlife.presentation.controller;

import com.eci.sportlife.application.service.ProductService;
import com.eci.sportlife.presentation.dto.product.CreateProductRequest;
import com.eci.sportlife.presentation.dto.product.ProductResponse;
import com.eci.sportlife.presentation.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

/**
 * Controlador REST para productos
 */
@RestController
@RequestMapping("/products")
@AllArgsConstructor
@Slf4j
@Tag(name = "Products", description = "API de gestión de productos")
public class ProductController {
    
    private final ProductService productService;
    
    @PostMapping
    @Operation(summary = "Crear nuevo producto", security = @SecurityRequirement(name = "Bearer JWT"))
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        log.info("Solicitud de creación de producto");
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Producto creado exitosamente", response));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProduct(@PathVariable Long id) {
        log.info("Obteniendo producto: {}", id);
        ProductResponse response = productService.getProduct(id);
        return ResponseEntity
                .ok(ApiResponse.success(response));
    }
    
    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(Pageable pageable) {
        log.info("Listando productos");
        Page<ProductResponse> response = productService.getAllProducts(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(response));
    }
    
    @GetMapping("/category/{category}")
    @Operation(summary = "Listar productos por categoría")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByCategory(
            @PathVariable String category,
            Pageable pageable) {
        log.info("Listando productos de categoría: {}", category);
        Page<ProductResponse> response = productService.getProductsByCategory(category, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(response));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Buscar productos")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProducts(
            @RequestParam String keyword,
            Pageable pageable) {
        log.info("Buscando productos con keyword: {}", keyword);
        Page<ProductResponse> response = productService.searchProducts(keyword, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", security = @SecurityRequirement(name = "Bearer JWT"))
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody CreateProductRequest request) {
        log.info("Actualizando producto: {}", id);
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity
                .ok(ApiResponse.success(response));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", security = @SecurityRequirement(name = "Bearer JWT"))
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        log.info("Eliminando producto: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity
                .ok(ApiResponse.success(204, "Producto eliminado exitosamente", null));
    }
}
