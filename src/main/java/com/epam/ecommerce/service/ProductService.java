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
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @PostConstruct
    public void initProducts() {
        Set<String> existingNames = productRepository.findAll().stream()
                .map(Product::getName)
                .map(name -> name.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<Product> missingProducts = starterProducts().stream()
                .filter(product -> !existingNames.contains(product.getName().toLowerCase(Locale.ROOT)))
                .toList();

        if (!missingProducts.isEmpty()) {
            productRepository.saveAll(missingProducts);
        }
    }

    private List<Product> starterProducts() {
        return List.of(
                starterProduct("Laptop", "High-performance laptop for work and study", "Electronics", 65000.0, 10),
                starterProduct("Wireless Mouse", "Ergonomic wireless mouse", "Electronics", 1200.0, 50),
                starterProduct("Java Programming Book", "Learn Spring Boot and Java", "Books", 850.0, 25),
                starterProduct("Mechanical Keyboard", "Tactile keyboard with a compact layout", "Electronics", 4499.0, 22),
                starterProduct("Noise-Canceling Headphones", "Comfortable over-ear headphones for focused listening", "Electronics", 8999.0, 15),
                starterProduct("Wireless Earbuds", "Lightweight earbuds with a charging case", "Electronics", 3999.0, 28),
                starterProduct("Bluetooth Speaker", "Portable speaker for home and travel", "Electronics", 2999.0, 18),
                starterProduct("USB-C Hub", "Multiport hub for your laptop workspace", "Electronics", 2199.0, 30),
                starterProduct("Portable SSD", "Fast, compact storage for files on the go", "Electronics", 5499.0, 12),
                starterProduct("Desk Lamp", "Adjustable warm-light lamp for your desk", "Home & Living", 1599.0, 20),
                starterProduct("Insulated Water Bottle", "Reusable stainless-steel bottle", "Home & Living", 799.0, 40),
                starterProduct("Ceramic Mug", "Everyday ceramic mug with a comfortable handle", "Home & Living", 399.0, 35),
                starterProduct("Canvas Tote Bag", "Reusable carry-all tote for everyday errands", "Accessories", 599.0, 25),
                starterProduct("Daily Planner", "Undated planner for notes and weekly goals", "Books", 449.0, 60),
                starterProduct("Yoga Mat", "Comfortable non-slip mat for home practice", "Lifestyle", 1199.0, 20)
        );
    }

    private static Product starterProduct(
            String name,
            String description,
            String category,
            double price,
            int stockQuantity) {
        return Product.builder()
                .name(name)
                .description(description)
                .category(category)
                .price(price)
                .stockQuantity(stockQuantity)
                .build();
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

        String normalizedName = normalizeFilter(name);
        String normalizedCategory = normalizeFilter(category);

        return productRepository.findAll().stream()
                .filter(product -> normalizedName == null
                        || product.getName().toLowerCase(Locale.ROOT).contains(normalizedName))
                .filter(product -> normalizedCategory == null
                        || product.getCategory().toLowerCase(Locale.ROOT).equals(normalizedCategory))
                .filter(product -> minPrice == null || product.getPrice() >= minPrice)
                .filter(product -> maxPrice == null || product.getPrice() <= maxPrice)
                .map(ProductDto::fromEntity)
                .toList();
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}