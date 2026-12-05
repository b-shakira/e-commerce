package com.epam.ecommerce;

import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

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

	@Test
	void contextLoads() {
	}

	@Test
	void priceRangeFinderUsesTheNativeQuery() {
	    Product product = productRepository.save(Product.builder()
	            .name("Query Test Product")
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
