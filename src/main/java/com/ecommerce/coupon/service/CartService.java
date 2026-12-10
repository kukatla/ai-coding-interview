package com.ecommerce.coupon.service;

import com.ecommerce.coupon.dto.CreateCartRequest;
import com.ecommerce.coupon.dto.CreateCartRequest.CartItemRequest;
import com.ecommerce.coupon.dto.CreateCartResponse;
import com.ecommerce.coupon.entity.Cart;
import com.ecommerce.coupon.entity.Product;
import com.ecommerce.coupon.entity.User;
import com.ecommerce.coupon.exception.ResourceNotFoundException;
import com.ecommerce.coupon.repository.CartRepository;
import com.ecommerce.coupon.repository.ProductRepository;
import com.ecommerce.coupon.repository.UserRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling shopping cart creation and persistence.
 */
@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    /**
     * Creates and persists a cart for the specified user containing the requested products and quantities.
     */
    @Transactional
    public CreateCartResponse createCart(Long userId, CreateCartRequest request) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(request, "request must not be null");
        if (request.cart() == null || request.cart().isEmpty()) {
            throw new IllegalArgumentException("cart must contain at least one item");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Set<Long> requestedProductIds = request.cart().stream()
                .map(CartItemRequest::productId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Map<Long, Product> productsById = productRepository.findAllById(requestedProductIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        List<Long> missingProductIds = requestedProductIds.stream()
                .filter(id -> !productsById.containsKey(id))
                .toList();
        if (!missingProductIds.isEmpty()) {
            throw new ResourceNotFoundException("Products not found for ids: " + missingProductIds);
        }

        Cart cart = new Cart(user);
        for (CartItemRequest itemRequest : request.cart()) {
            Product product = productsById.get(itemRequest.productId());
            cart.addItem(product, itemRequest.resolvedQuantity());
        }

        Cart savedCart = cartRepository.save(cart);
        return CreateCartResponse.success(savedCart);
    }
}
