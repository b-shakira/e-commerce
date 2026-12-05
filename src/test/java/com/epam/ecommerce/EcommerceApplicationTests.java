package com.epam.ecommerce;

import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:ecommercedb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=test-only-signing-key-that-is-at-least-thirty-two-characters",
        "ecommerce.admin.password=test-only-admin-password"
})
class EcommerceApplicationTests {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private EntityManager entityManager;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void findByIdUsesTheNativeQuery() {
	    Product product = productRepository.save(Product.builder()
	            .name("Native Query Test Product")
	            .description("Used to verify the product id query")
	            .category("Tests")
	            .price(123.45)
	            .stockQuantity(2)
	            .build());

	    entityManager.flush();
	    entityManager.clear();

	    assertThat(productRepository.findById(product.getId()))
	            .get()
	            .extracting(Product::getId)
	            .isEqualTo(product.getId());
	}

	@Test
	void priceRangeFinderReturnsMatchingProducts() {
	    Product product = productRepository.save(Product.builder()
	            .name("Price Range Test Product")
	            .description("Used to verify the price range finder")
	            .category("Tests")
	            .price(123.45)
	            .stockQuantity(2)
	            .build());

	    assertThat(productRepository.findByPriceBetween(123.0, 124.0))
	            .extracting(Product::getId)
	            .contains(product.getId());
	}

}
