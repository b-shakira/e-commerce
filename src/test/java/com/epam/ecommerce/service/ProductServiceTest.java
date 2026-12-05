package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.ProductDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Gaming laptop")
                .category("Electronics")
                .price(50000.0)
                .stockQuantity(5)
                .build();
    }

    @Test
    void getProductById_whenFound_shouldReturnProductDto() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDto result = productService.getProductById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Laptop");
        assertThat(result.getPrice()).isEqualTo(50000.0);
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void getProductById_whenNotFound_shouldThrowException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found");

        verify(productRepository, times(1)).findById(99L);
    }

    @Test
    void searchProducts_whenMinimumPriceExceedsMaximum_shouldThrowException() {
        assertThatThrownBy(() -> productService.searchProducts(null, null, 20.0, 10.0))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Minimum price");

        verifyNoInteractions(productRepository);
    }

    @Test
    void searchProductsAppliesNameCategoryAndPriceFiltersTogether() {
        Product mouse = Product.builder()
                .id(2L)
                .name("Wireless Mouse")
                .category("Electronics")
                .price(1200.0)
                .stockQuantity(10)
                .build();
        Product expensiveMouse = Product.builder()
                .id(3L)
                .name("Gaming Mouse")
                .category("Electronics")
                .price(5000.0)
                .stockQuantity(5)
                .build();
        when(productRepository.findAll()).thenReturn(List.of(product, mouse, expensiveMouse));

        List<ProductDto> result = productService.searchProducts(" mouse ", "electronics", 1000.0, 1500.0);

        assertThat(result).extracting(ProductDto::getName).containsExactly("Wireless Mouse");
    }

    @Test
    void searchProductsSupportsSingleSidedPriceFilter() {
        when(productRepository.findAll()).thenReturn(List.of(
                product,
                Product.builder()
                        .id(2L)
                        .name("Mug")
                        .category("Home & Living")
                        .price(399.0)
                        .stockQuantity(10)
                        .build()
        ));

        List<ProductDto> result = productService.searchProducts(null, null, null, 1000.0);

        assertThat(result).extracting(ProductDto::getName).containsExactly("Mug");
    }

    @Test
    void addProduct_shouldSaveAndReturnDto() {
        ProductDto dto = new ProductDto(null, "Phone", "Smartphone", "Electronics", 20000.0, 10);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductDto result = productService.addProduct(dto);

        assertThat(result).isNotNull();
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void initProductsAddsMissingStarterProductsWithoutDuplicatingExistingOnes() {
        List<Product> existingProducts = List.of(
                Product.builder().name("laptop").build(),
                Product.builder().name("Wireless Mouse").build(),
                Product.builder().name("Java Programming Book").build()
        );
        when(productRepository.findAll()).thenReturn(existingProducts);
        when(productRepository.saveAll(any())).thenAnswer(invocation -> {
            Iterable<Product> products = invocation.getArgument(0);
            List<Product> addedProducts = StreamSupport.stream(products.spliterator(), false).toList();

            assertThat(addedProducts).hasSize(12)
                    .extracting(Product::getName)
                    .contains("Mechanical Keyboard", "Yoga Mat")
                    .doesNotContain("Laptop", "Wireless Mouse", "Java Programming Book");
            return addedProducts;
        });

        productService.initProducts();

        verify(productRepository).findAll();
        verify(productRepository).saveAll(any());
    }
}