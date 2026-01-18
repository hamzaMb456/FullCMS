package com.example.project.controller;

import com.example.project.dto.ProductRequest;
import com.example.project.dto.ProductResponse;
import com.example.project.model.Product.ProductStatus;
import com.example.project.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "APIs for managing products")
public class ProductController {
    
    private final ProductService productService;
    
    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieve a list of all products")
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        log.info("Getting all products");
        List<ProductResponse> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/filtered")
    @Operation(summary = "Get products with filters", description = "Retrieve products with optional filters")
    public ResponseEntity<Page<ProductResponse>> getProductsWithFilters(
            @Parameter(description = "Filter by category ID") 
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Filter by status (active, inactive, or discontinued)") 
            @RequestParam(required = false) ProductStatus status,
            @Parameter(description = "Search term for name/description") 
            @RequestParam(required = false) String search,
            @Parameter(description = "Page number (0-based)") 
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") 
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") 
            @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Sort direction") 
            @RequestParam(defaultValue = "asc") String direction) {
        
        log.info("Getting products with filters - categoryId: {}, status: {}, search: {}", 
                categoryId, status, search);
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ProductResponse> products = productService.getProductsWithFilters(
                categoryId, status, search, pageable);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category", description = "Retrieve products belonging to a specific category")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(
            @Parameter(description = "Category ID") 
            @PathVariable Long categoryId) {
        log.info("Getting products by category: {}", categoryId);
        List<ProductResponse> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get products by status", description = "Retrieve products filtered by status")
    public ResponseEntity<List<ProductResponse>> getProductsByStatus(
            @Parameter(description = "Product status (active, inactive, or discontinued)") 
            @PathVariable ProductStatus status) {
        log.info("Getting products by status: {}", status);
        List<ProductResponse> products = productService.getProductsByStatus(status);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock products", description = "Retrieve products with stock below threshold")
    public ResponseEntity<List<ProductResponse>> getLowStockProducts(
            @Parameter(description = "Stock threshold") 
            @RequestParam(defaultValue = "10") Integer threshold) {
        log.info("Getting low stock products with threshold: {}", threshold);
        List<ProductResponse> products = productService.getLowStockProducts(threshold);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search products", description = "Search products by name or description")
    public ResponseEntity<List<ProductResponse>> searchProducts(
            @Parameter(description = "Search term") 
            @RequestParam String searchTerm) {
        log.info("Searching products with term: {}", searchTerm);
        List<ProductResponse> products = productService.searchProducts(searchTerm);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve a specific product by its ID")
    public ResponseEntity<ProductResponse> getProductById(
            @Parameter(description = "Product ID") 
            @PathVariable Long id) {
        log.info("Getting product by id: {}", id);
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create product", description = "Create a new product (Admin only)")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {
        log.info("Creating new product: {}", request.getName());
        ProductResponse createdProduct = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update product", description = "Update an existing product (Admin only)")
    public ResponseEntity<ProductResponse> updateProduct(
            @Parameter(description = "Product ID") 
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        log.info("Updating product {}: {}", id, request.getName());
        ProductResponse updatedProduct = productService.updateProduct(id, request);
        return ResponseEntity.ok(updatedProduct);
    }
    
    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update product stock", description = "Update only the stock quantity of a product (Admin only)")
    public ResponseEntity<Void> updateProductStock(
            @Parameter(description = "Product ID") 
            @PathVariable Long id,
            @Parameter(description = "New stock quantity") 
            @RequestParam Integer stock) {
        log.info("Updating stock for product {} to {}", id, stock);
        productService.updateProductStock(id, stock);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete product", description = "Delete a product (Admin only)")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID") 
            @PathVariable Long id) {
        log.warn("Deleting product with id: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
