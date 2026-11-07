package com.gamestore.categories.service;

import com.gamestore.categories.dto.CategoryRequest;
import com.gamestore.categories.dto.CategoryResponse;
import com.gamestore.categories.dto.UpdateCategoryStatusRequest;
import com.gamestore.categories.entity.Category;
import com.gamestore.categories.entity.CategoryStatus;
import com.gamestore.categories.repository.CategoryRepository;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // ==========================================
    // GET ALL CATEGORIES
    // ==========================================

    public List<CategoryResponse> findAll() {

        return categoryRepository
            .findAll(Sort.by(Sort.Direction.ASC, "name"))
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // ==========================================
    // GET CATEGORY BY ID
    // ==========================================

    public CategoryResponse findById(UUID id) {

        Category category = findCategoryOrThrow(id);

        return toResponse(category);
    }

    // ==========================================
    // CREATE CATEGORY
    // ==========================================

    public CategoryResponse create(CategoryRequest request) {

        String normalizedName = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A category with this name already exists"
            );
        }

        Category category = new Category();

        category.setName(normalizedName);
        category.setDescription(normalizeDescription(request.description()));
        category.setStatus(CategoryStatus.ACTIVE);

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    // ==========================================
    // UPDATE CATEGORY
    // ==========================================

    public CategoryResponse update(UUID id, CategoryRequest request) {

        Category category = findCategoryOrThrow(id);

        String normalizedName = request.name().trim();

        boolean nameExists = categoryRepository
            .findByNameIgnoreCase(normalizedName)
            .filter(existing -> !existing.getId().equals(id))
            .isPresent();

        if (nameExists) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A category with this name already exists"
            );
        }

        category.setName(normalizedName);
        category.setDescription(normalizeDescription(request.description()));

        Category updatedCategory = categoryRepository.save(category);

        return toResponse(updatedCategory);
    }

    // ==========================================
    // UPDATE CATEGORY STATUS
    // ==========================================

    @Transactional
    public CategoryResponse updateStatus(
            UUID id,
            UpdateCategoryStatusRequest request
    ) {
        Category category = findCategoryOrThrow(id);

        if (category.getStatus() == request.status()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Category is already " + request.status().name().toLowerCase() + "."
            );
        }

        category.setStatus(request.status());

        return toResponse(category);
    }
    
    // ==========================================
    // DELETE CATEGORY
    // ==========================================

    public void delete(UUID id) {

        Category category = findCategoryOrThrow(id);

        long productsCount =
            categoryRepository.countProductsByCategoryId(id);

        if (productsCount > 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete a category that contains products. Deactivate it instead."
            );
        }

        categoryRepository.delete(category);
    }

    // ==========================================
    // PRIVATE HELPER METHODS
    // ==========================================

    private Category findCategoryOrThrow(UUID id) {

        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Category not found"
            ));
    }

    private CategoryResponse toResponse(Category category) {

        long productsCount =
            categoryRepository.countProductsByCategoryId(category.getId());

        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            productsCount,
            category.getStatus(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }

    private String normalizeDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }
}