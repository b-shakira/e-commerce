package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.CartDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.Cart;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.User;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.ProductRepository;
import com.epam.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartDto getCart(String username) {
        Cart cart = getCartByUser(username);
        return CartDto.fromEntity(cart);
    }

    public CartDto addToCart(String username, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than 0");
        }

        Cart cart = getCartByUser(username);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        if (product.getStockQuantity() < quantity) {
            throw new BadRequestException("Insufficient stock. Available: " + product.getStockQuantity());
        }

        // Check if item already exists in cart
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            int newQty = existingItem.getQuantity() + quantity;
            if (product.getStockQuantity() < newQty) {
                throw new BadRequestException("Insufficient stock for requested total quantity");
            }
            existingItem.setQuantity(newQty);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();
            cart.addItem(newItem);
        }

        Cart saved = cartRepository.save(cart);
        return CartDto.fromEntity(saved);
    }

    public CartDto removeFromCart(String username, Long productId) {
        Cart cart = getCartByUser(username);

        CartItem itemToRemove = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found in cart"));

        cart.removeItem(itemToRemove);
        Cart saved = cartRepository.save(cart);
        return CartDto.fromEntity(saved);
    }

    public CartDto clearCart(String username) {
        Cart cart = getCartByUser(username);
        cart.getItems().clear();
        Cart saved = cartRepository.save(cart);
        return CartDto.fromEntity(saved);
    }

    public Cart getCartByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder().user(user).build();
                    return cartRepository.save(newCart);
                });
    }
}