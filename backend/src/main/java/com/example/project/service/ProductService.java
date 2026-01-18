package com.example.project.service;

import com.example.project.dto.ProductRequest;
import com.example.project.dto.ProductResponse;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.BusinessRuleException;
import com.example.project.model.Product;
import com.example.project.model.Category;
import com.example.project.repository.ProductRepository;
import com.example.project.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {
    
    private static final String PRODUCT_NOT_FOUND_MSG = "Product not found with id: ";
    private static final String CATEGORY_NOT_FOUND_MSG = "Category not found with id: ";
    private static final String PRODUCT_ALREADY_EXISTS_MSG = "Product already exists with name: ";
    
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        log.debug("Fetching all products");
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsWithFilters(Long categoryId, 
                                                     Product.ProductStatus status, 
                                                     String search, 
                                                     Pageable pageable) {
        log.debug("Fetching products with filters - categoryId: {}, status: {}, search: {}", 
                 categoryId, status, search);
        
        Page<Product> products = productRepository.findWithFilters(categoryId, status, search, pageable);
        return products.map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        log.debug("Fetching products by category id: {}", categoryId);
        
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(CATEGORY_NOT_FOUND_MSG + categoryId);
        }
        
        return productRepository.findByCategoryId(categoryId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByStatus(Product.ProductStatus status) {
        log.debug("Fetching products by status: {}", status);
        return productRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts(Integer threshold) {
        log.debug("Fetching products with low stock (threshold: {})", threshold);
        return productRepository.findByStockLessThanEqual(threshold).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String searchTerm) {
        log.debug("Searching products with term: {}", searchTerm);
        return productRepository.findByNameOrDescriptionContainingIgnoreCase(searchTerm, searchTerm)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        log.debug("Fetching product by id: {}", id);
        Product product = productRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_NOT_FOUND_MSG + id));
        return mapToResponse(product);
    }
    
    public ProductResponse createProduct(ProductRequest request) {
        log.debug("Creating new product: {}", request.getName());
        
        if (productRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(PRODUCT_ALREADY_EXISTS_MSG + request.getName());
        }
        
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(CATEGORY_NOT_FOUND_MSG + request.getCategoryId()));
        
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(category)
                .price(request.getPrice())
                .stock(request.getStock())
                .imageUrl(request.getImageUrl() != null && !request.getImageUrl().trim().isEmpty() 
                    ? request.getImageUrl() 
                    : "https://images.unsplash.com/photo-1557821552-17105176677c?w=500&h=300&fit=crop")
                .status(request.getStatus())
                .build();
        
        Product savedProduct = productRepository.save(product);
        log.info("Created product with id: {}", savedProduct.getId());
        
        return mapToResponse(savedProduct);
    }
    
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.debug("Updating product with id: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_NOT_FOUND_MSG + id));
        
        if (!product.getName().equalsIgnoreCase(request.getName()) && 
            productRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(PRODUCT_ALREADY_EXISTS_MSG + request.getName());
        }
        
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(CATEGORY_NOT_FOUND_MSG + request.getCategoryId()));
        
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setStatus(request.getStatus());
        
        Product updatedProduct = productRepository.save(product);
        log.info("Updated product with id: {}", updatedProduct.getId());
        
        return mapToResponse(updatedProduct);
    }
    
    public void updateProductStock(Long id, Integer newStock) {
        log.debug("Updating stock for product {} to {}", id, newStock);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_NOT_FOUND_MSG + id));
        
        if (newStock < 0) {
            throw new BusinessRuleException("Stock cannot be negative");
        }
        
        product.setStock(newStock);
        productRepository.save(product);
        log.info("Updated stock for product {} to {}", id, newStock);
    }
    
    public void deleteProduct(Long id) {
        log.debug("Deleting product with id: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_NOT_FOUND_MSG + id));
        
        productRepository.delete(product);
        log.info("Deleted product with id: {}", id);
    }
    
    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .price(product.getPrice())
                .stock(product.getStock())
                .image_url(product.getImageUrl())
                .status(product.getStatus())
                .created_at(product.getCreatedAt())
                .last_modified(product.getLastModified())
                .build();
    }
}
