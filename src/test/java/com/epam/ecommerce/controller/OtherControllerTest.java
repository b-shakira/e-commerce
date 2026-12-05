package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.CartDto;
import com.epam.ecommerce.dto.OrderDto;
import com.epam.ecommerce.dto.UserDto;
import com.epam.ecommerce.security.JwtUtil;
import com.epam.ecommerce.service.CartService;
import com.epam.ecommerce.service.OrderService;
import com.epam.ecommerce.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        CartController.class,
        OrderController.class,
        UserController.class
})
@AutoConfigureMockMvc(addFilters = false)
class OtherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CartService cartService;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void registerReturnsCreatedUser() throws Exception {
        when(userService.register(any())).thenReturn(
                new UserDto(1L, "customer", "customer@example.com", "Customer", "Address", "CUSTOMER"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "customer",
                                  "email": "customer@example.com",
                                  "password": "secret123",
                                  "fullName": "Customer",
                                  "address": "Address"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("customer"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        verify(userService).register(any());
    }

    @Test
    void loginRejectsBlankCredentialsBeforeCallingService() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void getCartUsesAuthenticatedPrincipalName() throws Exception {
        when(cartService.getCart("customer")).thenReturn(new CartDto(List.of(), 0.0));

        mockMvc.perform(get("/api/cart").principal(() -> "customer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalPrice").value(0.0));

        verify(cartService).getCart("customer");
    }

    @Test
    void getOrderHistoryReturnsOrdersForPrincipal() throws Exception {
        OrderDto order = new OrderDto(
                7L,
                1L,
                "Customer",
                "customer",
                LocalDateTime.of(2026, 1, 2, 3, 4),
                "PLACED",
                25.0,
                List.of());
        when(orderService.getUserOrders("customer")).thenReturn(List.of(order));

        mockMvc.perform(get("/api/orders/history").principal(() -> "customer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].status").value("PLACED"))
                .andExpect(jsonPath("$[0].customerName").value("Customer"))
                .andExpect(jsonPath("$[0].customerUsername").value("customer"));

        verify(orderService).getUserOrders("customer");
    }

    @Test
    void getProfileReturnsUserForPrincipal() throws Exception {
        when(userService.getProfile("customer")).thenReturn(
                new UserDto(1L, "customer", "customer@example.com", "Customer", "Address", "CUSTOMER"));

        mockMvc.perform(get("/api/users/me").principal(() -> "customer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("customer"));

        verify(userService).getProfile("customer");
    }
}
