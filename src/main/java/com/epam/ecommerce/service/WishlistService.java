package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.ProductDto;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.User;
import com.epam.ecommerce.model.WishlistItem;
import com.epam.ecommerce.repository.ProductRepository;
import com.epam.ecommerce.repository.UserRepository;
import com.epam.ecommerce.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductDto> getWishlist(String username) {
        return wishlistItemRepository.findByUser_UsernameOrderByIdDesc(username).stream()
                .map(item -> ProductDto.fromEntity(item.getProduct()))
                .toList();
    }

    @Transactional
    public ProductDto addProduct(String username, Long productId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (!wishlistItemRepository.existsByUser_UsernameAndProduct_Id(username, productId)) {
            wishlistItemRepository.save(WishlistItem.builder()
                    .user(user)
                    .product(product)
                    .build());
        }

        return ProductDto.fromEntity(product);
    }

    @Transactional
    public void removeProduct(String username, Long productId) {
        WishlistItem item = wishlistItemRepository
                .findByUser_UsernameAndProduct_Id(username, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in wishlist"));
        wishlistItemRepository.delete(item);
    }
}
