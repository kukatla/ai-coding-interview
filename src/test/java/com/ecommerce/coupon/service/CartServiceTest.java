package com.ecommerce.coupon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ecommerce.coupon.dto.CreateCartRequest;
import com.ecommerce.coupon.dto.CreateCartRequest.CartItemRequest;
import com.ecommerce.coupon.dto.CreateCartResponse;
import com.ecommerce.coupon.dto.ResponseStatus;
import com.ecommerce.coupon.entity.Cart;
import com.ecommerce.coupon.entity.Product;
import com.ecommerce.coupon.entity.User;
import com.ecommerce.coupon.exception.ResourceNotFoundException;
import com.ecommerce.coupon.repository.CartRepository;
import com.ecommerce.coupon.repository.ProductRepository;
import com.ecommerce.coupon.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRepository, userRepository, productRepository);
    }

    @Test
    void createCartDefaultsQuantityAndAggregatesDuplicateProducts() {
        User user = new User("Asha", "asha@example.com", "Bangalore", true);
        ReflectionTestUtils.setField(user, "id", 10L);

        Product milk = new Product("Amul Milk", new BigDecimal("60.00"), "amul", "dairy");
        ReflectionTestUtils.setField(milk, "id", 1L);

        Product butter = new Product("Amul Butter", new BigDecimal("250.00"), "amul", "dairy");
        ReflectionTestUtils.setField(butter, "id", 2L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(productRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(milk, butter));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> {
            Cart saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 100L);
            return saved;
        });

        CreateCartRequest request = new CreateCartRequest(List.of(
                new CartItemRequest(1L, null),
                new CartItemRequest(1L, 2),
                new CartItemRequest(2L, 1)
        ));

        CreateCartResponse response = cartService.createCart(10L, request);

        assertEquals(ResponseStatus.SUCCESS, response.status());
        assertEquals(100L, response.cart().cartId());
        assertEquals(10L, response.cart().userId());
        assertEquals(2, response.cart().items().size());
        assertEquals(3, response.cart().items().get(0).quantity());
        assertEquals(new BigDecimal("430.00"), response.cart().totalValue());
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void createCartThrowsWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        CreateCartRequest request = new CreateCartRequest(List.of(new CartItemRequest(1L, 1)));

        assertThrows(ResourceNotFoundException.class, () -> cartService.createCart(99L, request));
    }

    @Test
    void createCartThrowsWhenAnyProductIsMissing() {
        User user = new User("Asha", "asha@example.com", "Bangalore", true);
        ReflectionTestUtils.setField(user, "id", 10L);

        Product milk = new Product("Amul Milk", new BigDecimal("60.00"), "amul", "dairy");
        ReflectionTestUtils.setField(milk, "id", 1L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(productRepository.findAllById(Set.of(1L, 999L))).thenReturn(List.of(milk));

        CreateCartRequest request = new CreateCartRequest(List.of(
                new CartItemRequest(1L, 1),
                new CartItemRequest(999L, 2)
        ));

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> cartService.createCart(10L, request));
        assertEquals("Products not found for ids: [999]", ex.getMessage());
    }
}
