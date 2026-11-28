package com.shelfies.backend.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByName(String name);

    // Products filtered by category and/or name search (a null filter is ignored), newest first
    @Query("""
        SELECT p FROM Product p
        WHERE (:category IS NULL OR p.category = :category)
          AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY p.lastUpdated DESC
    """)
    List<Product> searchProducts(String category, String search);

    // Total number of items in stock (sum of every product's count)
    @Query("SELECT COALESCE(SUM(p.count), 0) FROM Product p")
    Long sumAllCounts();

    // How many different categories have at least one product
    @Query("SELECT COUNT(DISTINCT p.category) FROM Product p")
    Long countDistinctCategories();

    // How many products have a count at or below the given number
    long countByCountLessThanEqual(Integer count);
}
