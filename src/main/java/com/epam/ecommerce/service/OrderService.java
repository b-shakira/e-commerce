package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.OrderDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.*;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.OrderRepository;
import com.epam.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderDto placeOrder(String username) {
        Cart cart = cartService.getCartByUser(username);

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place order: cart is empty");
        }

        cart.getItems().stream()
                .filter(item -> item.getProduct().getStockQuantity() < item.getQuantity())
                .findFirst()
                .ifPresent(item -> {
                    throw new BadRequestException(
                            "Insufficient stock for product: " + item.getProduct().getName());
                });

        // Create order
        Order order = Order.builder()
                .user(cart.getUser())
                .totalAmount(cart.getTotalPrice())
                .status(Order.OrderStatus.PLACED)
                .orderDate(LocalDateTime.now())
                .build();

        // Convert cart items to order items and reduce product stock
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .price(product.getPrice())
                    .quantity(cartItem.getQuantity())
                    .build();

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        // Clear cart after successful order
        cart.getItems().clear();
        cartRepository.save(cart);

        return OrderDto.fromEntity(savedOrder);
    }

    @Transactional
    public List<OrderDto> getUserOrders(String username) {
        User user = cartService.getCartByUser(username).getUser();
        return orderRepository.findByUser(user).stream()
                .map(OrderDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long id, String username, boolean isAdmin) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        if (!isAdmin && !order.getUser().getUsername().equals(username)) {
            throw new BadRequestException("You are not authorized to view this order");
        }

        return OrderDto.fromEntity(order);
    }
}