package com.epam.ecommerce.dto;

import com.epam.ecommerce.model.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private String customerUsername;
    private LocalDateTime orderDate;
    private String status;
    private double totalAmount;
    private List<OrderItemDto> items;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderItemDto {
        private Long productId;
        private String productName;
        private double price;
        private int quantity;
        private double subtotal;
    }

    public static OrderDto fromEntity(Order order) {
        String customerName = order.getUser().getFullName();
        if (customerName == null || customerName.isBlank()) {
            customerName = order.getUser().getUsername();
        }

        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(item -> new OrderItemDto(
                        item.getProductId(),
                        item.getProductName(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getSubtotal()
                ))
                .collect(Collectors.toList());

        return new OrderDto(
                order.getId(),
                order.getUser().getId(),
                customerName,
                order.getUser().getUsername(),
                order.getOrderDate(),
                order.getStatus().name(),
                order.getTotalAmount(),
                itemDtos
        );
    }
}