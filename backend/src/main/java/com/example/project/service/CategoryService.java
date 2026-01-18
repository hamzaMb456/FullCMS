package com.example.project.service;

import com.example.project.dto.CategoryRequest;
import com.example.project.dto.CategoryResponse;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.model.Category;
import com.example.project.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryService {
    
    private static final String CATEGORY_NOT_FOUND_MSG = "Category not found with id: ";
    private static final String CATEGORY_ALREADY_EXISTS_MSG = "Category already exists with name: ";
    
    private final CategoryRepository categoryRepository;
    
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.debug("Fetching all categories");
        return categoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategoriesByStatus(Category.CategoryStatus status) {
        log.debug("Fetching categories by status: {}", status);
        return categoryRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        log.debug("Fetching category by id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(CATEGORY_NOT_FOUND_MSG + id));
        return mapToResponse(category);
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponse> searchCategories(String name) {
        log.debug("Searching categories by name: {}", name);
        return categoryRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public CategoryResponse createCategory(CategoryRequest request) {
        log.debug("Creating new category: {}", request.getName());
        
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(CATEGORY_ALREADY_EXISTS_MSG + request.getName());
        }
        
        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl() != null && !request.getImageUrl().trim().isEmpty() 
                    ? request.getImageUrl() 
                    : "https://images.unsplash.com/photo-1557821552-17105176677c?w=500&h=300&fit=crop")
                .status(request.getStatus())
                .build();
        
        Category savedCategory = categoryRepository.save(category);
        log.info("Created category with id: {}", savedCategory.getId());
        
        return mapToResponse(savedCategory);
    }
    
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        log.debug("Updating category with id: {}", id);
        
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(CATEGORY_NOT_FOUND_MSG + id));
        
        if (!category.getName().equalsIgnoreCase(request.getName()) && 
            categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException(CATEGORY_ALREADY_EXISTS_MSG + request.getName());
        }
        
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setStatus(request.getStatus());
        
        Category updatedCategory = categoryRepository.save(category);
        log.info("Updated category with id: {}", updatedCategory.getId());
        
        return mapToResponse(updatedCategory);
    }
    
    public void deleteCategory(Long id) {
        log.debug("Deleting category with id: {}", id);
        
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(CATEGORY_NOT_FOUND_MSG + id));
        
        long productCount = categoryRepository.countProductsByCategoryId(id);
        if (productCount > 0) {
            log.warn("Deleting category {} with {} products", id, productCount);
        }
        
        categoryRepository.delete(category);
        log.info("Deleted category with id: {}", id);
    }
    
    private CategoryResponse mapToResponse(Category category) {
        long productCount = categoryRepository.countProductsByCategoryId(category.getId());
        
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .image_url(category.getImageUrl())
                .status(category.getStatus())
                .productCount(productCount)
                .created_at(category.getCreatedAt())
                .last_modified(category.getLastModified())
                .build();
    }
}
