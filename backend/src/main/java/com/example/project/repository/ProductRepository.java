package com.example.project.repository;

import com.example.project.model.Product;
import com.example.project.model.Product.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByCategoryId(Long categoryId);
    
    List<Product> findByStatus(ProductStatus status);
    
    List<Product> findByCategoryIdAndStatus(Long categoryId, ProductStatus status);
    
    List<Product> findByStockLessThanEqual(Integer stock);
    
    List<Product> findByStockEquals(Integer stock);
    
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% OR p.description LIKE %:description%")
    List<Product> findByNameOrDescriptionContainingIgnoreCase(@Param("name") String name, 
                                                           @Param("description") String description);
    
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND " +
           "(p.name LIKE %:search% OR p.description LIKE %:search%)")
    List<Product> findByCategoryAndSearch(@Param("categoryId") Long categoryId, 
                                        @Param("search") String search);
    
    @Query("SELECT p FROM Product p WHERE " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(p.name LIKE %:search% OR p.description LIKE %:search%)")
    Page<Product> findWithFilters(@Param("categoryId") Long categoryId,
                                @Param("status") ProductStatus status,
                                @Param("search") String search,
                                Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                  @Param("maxPrice") BigDecimal maxPrice);
    
    boolean existsByNameIgnoreCase(String name);
    
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category WHERE p.id = :productId")
    Optional<Product> findByIdWithCategory(@Param("productId") Long productId);
}
