package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.OrderDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.exception.ResourceNotFoundException;
import com.epam.ecommerce.model.Cart;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.Order;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.User;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.OrderRepository;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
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
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartService cartService;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("customer")
                .fullName("Test Customer")
                .role(User.Role.CUSTOMER)
                .build();
        product = Product.builder()
                .id(2L)
                .name("Keyboard")
                .price(25.0)
                .stockQuantity(5)
                .build();
        cart = Cart.builder().id(3L).user(user).build();
        cart.addItem(CartItem.builder().product(product).quantity(2).build());
    }

    @Test
    void placeOrderCreatesOrderDecrementsStockAndClearsCart() {
        when(cartService.getCartByUser("customer")).thenReturn(cart);
        when(productRepository.save(product)).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cartRepository.save(cart)).thenReturn(cart);

        OrderDto result = orderService.placeOrder("customer");

        assertThat(result.getTotalAmount()).isEqualTo(50.0);
        assertThat(result.getCustomerName()).isEqualTo("Test Customer");
        assertThat(result.getCustomerUsername()).isEqualTo("customer");
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getProductName()).isEqualTo("Keyboard");
        assertThat(result.getItems().get(0).getPrice()).isEqualTo(25.0);
        assertThat(result.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(result.getItems().get(0).getSubtotal()).isEqualTo(50.0);
        assertThat(product.getStockQuantity()).isEqualTo(3);
        assertThat(cart.getItems()).isEmpty();
        verify(orderRepository).save(any(Order.class));
        verify(cartRepository).save(cart);
    }

    @Test
    void placeOrderRejectsAnEmptyCart() {
        cart.getItems().clear();
        when(cartService.getCartByUser("customer")).thenReturn(cart);

        assertThatThrownBy(() -> orderService.placeOrder("customer"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cart is empty");

        verifyNoInteractions(orderRepository);
    }

    @Test
    void placeOrderRejectsInsufficientStock() {
        product.setStockQuantity(1);
        when(cartService.getCartByUser("customer")).thenReturn(cart);

        assertThatThrownBy(() -> orderService.placeOrder("customer"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Insufficient stock");

        verifyNoInteractions(orderRepository);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void getOrderByIdRejectsAnotherCustomersOrder() {
        Order order = Order.builder()
                .id(9L)
                .user(user)
                .status(Order.OrderStatus.PLACED)
                .build();
        when(orderRepository.findById(9L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getOrderById(9L, "someone-else", false))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not authorized");
    }

    @Test
    void getOrderByIdThrowsWhenOrderDoesNotExist() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L, "customer", false))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Order not found");
    }
}
