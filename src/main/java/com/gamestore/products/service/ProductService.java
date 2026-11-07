
package com.gamestore.products.service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.gamestore.categories.entity.Category;
import com.gamestore.categories.entity.CategoryStatus;
import com.gamestore.categories.repository.CategoryRepository;

import com.gamestore.products.dto.ProductRequest;
import com.gamestore.products.dto.ProductResponse;
import com.gamestore.products.dto.UpdateProductStatusRequest;
import com.gamestore.products.entity.Product;
import com.gamestore.products.entity.ProductStatus;
import com.gamestore.products.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Get all products
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get product by ID
    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        Product product = findProductOrThrow(id);
        return toResponse(product);
    }

    // Create product
    public ProductResponse create(ProductRequest request) {

        // Validate category first
        Category category = findActiveCategoryOrThrow(request.categoryId());

        String sku = normalizeSku(request.sku());

        // Check duplicate SKU
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A product with SKU '" + sku + "' already exists. Please use a different SKU."
            );
        }

        Product product = new Product();

        product.setCategory(category);
        product.setName(normalizeText(request.name()));
        product.setSku(sku);
        product.setDescription(normalizeDescription(request.description()));
        product.setSellingPrice(request.sellingPrice());
        product.setImageUrl(normalizeDescription(request.imageUrl()));
        product.setStatus(ProductStatus.ACTIVE);

        return toResponse(productRepository.save(product));
    }

    // Update product
    public ProductResponse update(UUID id, ProductRequest request) {

        Product product = findProductOrThrow(id);

        // Validate category first
        Category category = findActiveCategoryOrThrow(request.categoryId());

        String sku = normalizeSku(request.sku());

        // Check whether another product already uses this SKU
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A product with SKU '" + sku + "' already exists. Please use a different SKU."
            );
        }

        product.setCategory(category);
        product.setName(normalizeText(request.name()));
        product.setSku(sku);
        product.setDescription(normalizeDescription(request.description()));
        product.setSellingPrice(request.sellingPrice());
        product.setImageUrl(normalizeDescription(request.imageUrl()));

        return toResponse(productRepository.save(product));
    }

    // Update product status
    public ProductResponse updateStatus(
            UUID id,
            UpdateProductStatusRequest request
    ) {
        Product product = findProductOrThrow(id);

        if (product.getStatus() == request.status()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Product is already "
                    + request.status().name().toLowerCase(Locale.ROOT)
                    + ". No changes were made."
            );
        }

        product.setStatus(request.status());

        return toResponse(productRepository.save(product));
    }

    // Delete product
    public void delete(UUID id) {
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
    }

    // Find product or return 404
    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "The requested product could not be found."
                ));
    }

    // Find active category or return an error
    private Category findActiveCategoryOrThrow(UUID categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "The selected category could not be found. Please select an existing category."
                ));

        if (category.getStatus() != CategoryStatus.ACTIVE) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "The selected category is inactive. Activate it before assigning products to it."
            );
        }

        return category;
    }

    // Convert entity to response DTO
    private ProductResponse toResponse(Product product) {

        return new ProductResponse(
            product.getId(),
            product.getCategory().getId(),
            product.getCategory().getName(),
            product.getName(),
            product.getSku(),
            product.getDescription(),
            product.getSellingPrice(),
            product.getImageUrl(),
            product.getStatus(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }

    private String normalizeText(String value) {
        return value.trim();
    }

    private String normalizeSku(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeDescription(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
