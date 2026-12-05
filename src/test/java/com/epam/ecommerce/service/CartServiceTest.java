package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.CartDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.model.Cart;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.User;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.ProductRepository;
import com.epam.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("customer").role(User.Role.CUSTOMER).build();
        product = Product.builder()
                .id(2L)
                .name("Keyboard")
                .price(25.0)
                .stockQuantity(5)
                .build();
        cart = Cart.builder().id(3L).user(user).build();

        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
    }

    @Test
    void addToCartAddsProductAndReturnsUpdatedCart() {
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto result = cartService.addToCart("customer", 2L, 2);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(result.getTotalPrice()).isEqualTo(50.0);
        verify(cartRepository).save(cart);
    }

    @Test
    void addToCartIncrementsExistingQuantity() {
        CartItem existingItem = CartItem.builder().cart(cart).product(product).quantity(2).build();
        cart.addItem(existingItem);
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto result = cartService.addToCart("customer", 2L, 1);

        assertThat(existingItem.getQuantity()).isEqualTo(3);
        assertThat(result.getTotalPrice()).isEqualTo(75.0);
    }

    @Test
    void addToCartRejectsQuantityAboveAvailableStock() {
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> cartService.addToCart("customer", 2L, 6))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Insufficient stock");

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void getCartByUserCreatesCartWhenOneDoesNotExist() {
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cart result = cartService.getCartByUser("customer");

        assertThat(result.getUser()).isEqualTo(user);
        verify(cartRepository).save(any(Cart.class));
    }
}
