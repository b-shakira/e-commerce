package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.AuthResponse;
import com.epam.ecommerce.dto.LoginRequest;
import com.epam.ecommerce.dto.ProfileUpdateRequest;
import com.epam.ecommerce.dto.RegisterRequest;
import com.epam.ecommerce.dto.UserDto;
import com.epam.ecommerce.exception.BadRequestException;
import com.epam.ecommerce.model.User;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.UserRepository;
import com.epam.ecommerce.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UserService userService;

    @Test
    void initAdminDoesNotRequirePasswordWhenAdminAlreadyExists() {
        when(userRepository.existsByUsername("admin")).thenReturn(true);

        userService.initAdmin();

        verify(userRepository).existsByUsername("admin");
        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, cartRepository);
    }

    @Test
    void initAdminRequiresPasswordWhenAdminDoesNotExist() {
        when(userRepository.existsByUsername("admin")).thenReturn(false);

        assertThatThrownBy(userService::initAdmin)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("ADMIN_PASSWORD must be set to create the default admin user.");

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, cartRepository);
    }

    @Test
    void initAdminCreatesAdminAndCartWhenPasswordIsConfigured() {
        ReflectionTestUtils.setField(userService, "adminPassword", "test-admin-password");
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(passwordEncoder.encode("test-admin-password")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.initAdmin();

        verify(userRepository).save(argThat(admin ->
                admin.getUsername().equals("admin")
                        && admin.getPassword().equals("encoded-password")
                        && admin.getRole() == User.Role.ADMIN));
        verify(cartRepository).save(argThat(cart -> cart.getUser().getUsername().equals("admin")));
    }

    @Test
    void registerSavesCustomerWithEncodedPasswordAndCart() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("customer");
        request.setEmail("customer@example.com");
        request.setPassword("secret123");
        request.setFullName("Test Customer");

        when(userRepository.existsByUsername("customer")).thenReturn(false);
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        UserDto result = userService.register(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getRole()).isEqualTo(User.Role.CUSTOMER.name());
        verify(userRepository).save(argThat(user ->
                user.getPassword().equals("encoded-password")
                        && user.getRole() == User.Role.CUSTOMER));
        verify(cartRepository).save(argThat(cart -> cart.getUser().getId().equals(1L)));
    }

    @Test
    void registerRejectsDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("customer");
        when(userRepository.existsByUsername("customer")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username is already taken");

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder, cartRepository);
    }

    @Test
    void loginAuthenticatesAndReturnsJwtResponse() {
        LoginRequest request = new LoginRequest();
        request.setUsername("customer");
        request.setPassword("secret123");
        User user = User.builder()
                .id(1L)
                .username("customer")
                .role(User.Role.CUSTOMER)
                .build();

        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("customer", "CUSTOMER")).thenReturn("jwt-token");

        AuthResponse result = userService.login(request);

        assertThat(result.getToken()).isEqualTo("jwt-token");
        assertThat(result.getUsername()).isEqualTo("customer");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void updateProfileChangesNameAndAddressWithoutChangingCredentials() {
        User user = User.builder()
                .id(1L)
                .username("customer")
                .email("customer@example.com")
                .password("encoded-password")
                .fullName("Old Name")
                .address("Old address")
                .role(User.Role.CUSTOMER)
                .build();
        ProfileUpdateRequest request = new ProfileUpdateRequest();
        request.setFullName("New Name");
        request.setAddress("New address");
        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserDto result = userService.updateProfile("customer", request);

        assertThat(result.getFullName()).isEqualTo("New Name");
        assertThat(result.getAddress()).isEqualTo("New address");
        assertThat(user.getEmail()).isEqualTo("customer@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded-password");
    }
}
