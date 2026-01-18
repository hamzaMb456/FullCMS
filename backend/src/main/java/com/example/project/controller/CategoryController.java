package com.example.project.controller;

import com.example.project.dto.CategoryRequest;
import com.example.project.dto.CategoryResponse;
import com.example.project.model.Category.CategoryStatus;
import com.example.project.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Category Management", description = "APIs for managing categories")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieve a list of all categories")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        log.info("Getting all categories");
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Get categories by status", description = "Retrieve categories filtered by status")
    public ResponseEntity<List<CategoryResponse>> getCategoriesByStatus(
            @Parameter(description = "Category status (active or inactive)") 
            @PathVariable CategoryStatus status) {
        log.info("Getting categories by status: {}", status);
        List<CategoryResponse> categories = categoryService.getCategoriesByStatus(status);
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search categories", description = "Search categories by name")
    public ResponseEntity<List<CategoryResponse>> searchCategories(
            @Parameter(description = "Search term for category name") 
            @RequestParam String name) {
        log.info("Searching categories with term: {}", name);
        List<CategoryResponse> categories = categoryService.searchCategories(name);
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieve a specific category by its ID")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @Parameter(description = "Category ID") 
            @PathVariable Long id) {
        log.info("Getting category by id: {}", id);
        CategoryResponse category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create category", description = "Create a new category (Admin only)")
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryRequest request) {
        log.info("Creating new category: {}", request.getName());
        CategoryResponse createdCategory = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update category", description = "Update an existing category (Admin only)")
    public ResponseEntity<CategoryResponse> updateCategory(
            @Parameter(description = "Category ID") 
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        log.info("Updating category {}: {}", id, request.getName());
        CategoryResponse updatedCategory = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(updatedCategory);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete category", description = "Delete a category and all its products (Admin only)")
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "Category ID") 
            @PathVariable Long id) {
        log.warn("Deleting category with id: {}", id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
