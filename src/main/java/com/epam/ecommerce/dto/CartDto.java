package com.epam.ecommerce.dto;

import com.epam.ecommerce.model.Cart;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDto {
    private List<CartItemDto> items;
    private double totalPrice;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CartItemDto {
        private Long productId;
        private String productName;
        private double price;
        private int quantity;
        private double subtotal;
    }

    public static CartDto fromEntity(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream()
                .map(item -> new CartItemDto(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .collect(Collectors.toList());

        return new CartDto(itemDtos, cart.getTotalPrice());
    }
}