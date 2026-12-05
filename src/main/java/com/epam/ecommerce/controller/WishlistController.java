package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.ProductDto;
import com.epam.ecommerce.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@PreAuthorize("hasRole('CUSTOMER')")
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<List<ProductDto>> getWishlist(Principal principal) {
        return ResponseEntity.ok(wishlistService.getWishlist(principal.getName()));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ProductDto> addProduct(Principal principal, @PathVariable Long productId) {
        return ResponseEntity.ok(wishlistService.addProduct(principal.getName(), productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeProduct(Principal principal, @PathVariable Long productId) {
        wishlistService.removeProduct(principal.getName(), productId);
        return ResponseEntity.noContent().build();
    }
}
