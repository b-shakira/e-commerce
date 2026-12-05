package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.OrderDto;
import com.epam.ecommerce.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderDto> placeOrder(Principal principal) {
        OrderDto order = orderService.placeOrder(principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    public ResponseEntity<OrderDto> getUserOrders(Principal principal) {
        // Return order history for customer
        List<OrderDto> orders = orderService.getUserOrders(principal.getName());
        return ResponseEntity.ok(orders.get(0)); // Or return list if preferred
    }

    @GetMapping("/history")
    public ResponseEntity<List<OrderDto>> getOrderHistory(Principal principal) {
        List<OrderDto> orders = orderService.getUserOrders(principal.getName());
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        List<OrderDto> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(Principal principal, @PathVariable Long id) {
        boolean isAdmin = principal.getName().equals("admin"); // simple admin check or check authorities
        OrderDto order = orderService.getOrderById(id, principal.getName(), isAdmin);
        return ResponseEntity.ok(order);
    }
}