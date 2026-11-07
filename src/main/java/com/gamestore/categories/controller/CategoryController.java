package com.gamestore.categories.controller;

import com.gamestore.categories.dto.CategoryRequest;
import com.gamestore.categories.dto.CategoryResponse;
import com.gamestore.categories.dto.UpdateCategoryStatusRequest;
import com.gamestore.categories.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // GET /api/v1/categories
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll() {

        return ResponseEntity.ok(categoryService.findAll());
    }

    // GET /api/v1/categories/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findById(
        @PathVariable UUID id
    ) {

        return ResponseEntity.ok(categoryService.findById(id));
    }

    // POST /api/v1/categories
    @PostMapping
    public ResponseEntity<CategoryResponse> create(
        @Valid @RequestBody CategoryRequest request
    ) {

        CategoryResponse response = categoryService.create(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    // PUT /api/v1/categories/{id}
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(
        @PathVariable UUID id,
        @Valid @RequestBody CategoryRequest request
    ) {

        return ResponseEntity.ok(
            categoryService.update(id, request)
        );
    }

    // PATCH /api/v1/categories/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<CategoryResponse> updateStatus(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateCategoryStatusRequest request
    ) {

        return ResponseEntity.ok(
            categoryService.updateStatus(id, request)
        );
    }

    // DELETE /api/v1/categories/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        @PathVariable UUID id
    ) {

        categoryService.delete(id);

        return ResponseEntity.noContent().build();
    }
}