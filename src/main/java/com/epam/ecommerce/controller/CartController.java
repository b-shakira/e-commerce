package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.CartDto;
import com.epam.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<CartDto> getCart(Principal principal) {
        CartDto cart = cartService.getCart(principal.getName());
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto> addToCart(
            Principal principal,
            @RequestParam Long productId,
            @RequestParam int quantity) {
        CartDto cart = cartService.addToCart(principal.getName(), productId, quantity);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartDto> removeFromCart(Principal principal, @PathVariable Long productId) {
        CartDto cart = cartService.removeFromCart(principal.getName(), productId);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping
    public ResponseEntity<CartDto> clearCart(Principal principal) {
        CartDto cart = cartService.clearCart(principal.getName());
        return ResponseEntity.ok(cart);
    }
}