package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.ProductDto;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.User;
import com.epam.ecommerce.model.WishlistItem;
import com.epam.ecommerce.repository.ProductRepository;
import com.epam.ecommerce.repository.UserRepository;
import com.epam.ecommerce.repository.WishlistItemRepository;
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
class WishlistServiceTest {

    @Mock
    private WishlistItemRepository wishlistItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private WishlistService wishlistService;

    @Test
    void addProductCreatesOneItemAndReturnsProduct() {
        User user = User.builder().id(1L).username("shopper").build();
        Product product = Product.builder().id(2L).name("Headphones").category("Electronics").price(100.0).build();
        when(userRepository.findByUsername("shopper")).thenReturn(Optional.of(user));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(wishlistItemRepository.existsByUser_UsernameAndProduct_Id("shopper", 2L)).thenReturn(false);

        ProductDto result = wishlistService.addProduct("shopper", 2L);

        assertThat(result.getName()).isEqualTo("Headphones");
        verify(wishlistItemRepository).save(any(WishlistItem.class));
    }

    @Test
    void addProductDoesNotCreateDuplicateItems() {
        User user = User.builder().id(1L).username("shopper").build();
        Product product = Product.builder().id(2L).name("Headphones").category("Electronics").price(100.0).build();
        when(userRepository.findByUsername("shopper")).thenReturn(Optional.of(user));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(wishlistItemRepository.existsByUser_UsernameAndProduct_Id("shopper", 2L)).thenReturn(true);

        wishlistService.addProduct("shopper", 2L);

        verify(wishlistItemRepository, never()).save(any(WishlistItem.class));
    }

    @Test
    void removeProductThrowsWhenItemIsNotInWishlist() {
        when(wishlistItemRepository.findByUser_UsernameAndProduct_Id("shopper", 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wishlistService.removeProduct("shopper", 2L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found in wishlist");

        verify(wishlistItemRepository, never()).delete(any(WishlistItem.class));
    }
}
