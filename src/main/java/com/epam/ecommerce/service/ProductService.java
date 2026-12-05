package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.ProductDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @PostConstruct
    public void initProducts() {
        if (productRepository.count() == 0) {
            productRepository.save(Product.builder()
                    .name("Laptop")
                    .description("High-performance laptop")
                    .category("Electronics")
                    .price(65000.0)
                    .stockQuantity(10)
                    .build());

            productRepository.save(Product.builder()
                    .name("Wireless Mouse")
                    .description("Ergonomic wireless mouse")
                    .category("Electronics")
                    .price(1200.0)
                    .stockQuantity(50)
                    .build());

            productRepository.save(Product.builder()
                    .name("Java Programming Book")
                    .description("Learn Spring Boot and Java")
                    .category("Books")
                    .price(850.0)
                    .stockQuantity(25)
                    .build());
        }
    }

    public ProductDto addProduct(ProductDto dto) {
        Product product = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .price(dto.getPrice())
                .stockQuantity(dto.getStockQuantity())
                .build();
        Product saved = productRepository.save(product);
        return ProductDto.fromEntity(saved);
    }

    public ProductDto updateProduct(Long id, ProductDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setCategory(dto.getCategory());
        product.setPrice(dto.getPrice());
        product.setStockQuantity(dto.getStockQuantity());

        Product updated = productRepository.save(product);
        return ProductDto.fromEntity(updated);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ProductDto.fromEntity(product);
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductDto::fromEntity)
                .toList();
    }

    public List<ProductDto> searchProducts(String name, String category, Double minPrice, Double maxPrice) {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new BadRequestException(
                    "Minimum price must not be greater than maximum price");
        }

        List<Product> products;

        if (name != null && category != null) {
            products = productRepository.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(name, category);
        } else if (name != null) {
            products = productRepository.findByNameContainingIgnoreCase(name);
        } else if (category != null) {
            products = productRepository.findByCategoryIgnoreCase(category);
        } else if (minPrice != null && maxPrice != null) {
            products = productRepository.findByPriceBetween(minPrice, maxPrice);
        } else {
            products = productRepository.findAll();
        }

        return products.stream()
                .map(ProductDto::fromEntity)
                .toList();
    }
}