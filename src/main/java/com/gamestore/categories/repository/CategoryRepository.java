package com.gamestore.categories.repository;

import com.gamestore.categories.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    // Count products belonging to a category
    @Query(
        value = """
            SELECT COUNT(*)
            FROM products
            WHERE category_id = :categoryId
            """,
        nativeQuery = true
    )
    long countProductsByCategoryId(
        @Param("categoryId") UUID categoryId
    );
}