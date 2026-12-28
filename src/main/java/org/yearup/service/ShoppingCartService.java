package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.dto.CartResponse;
import org.yearup.repository.CartItemRepository;

@Service
public class ShoppingCartService {
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public ShoppingCartService(CartItemRepository cartItemRepository, ProductService productService) {
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    public CartResponse getByUserId(int userId) {
        // load the user's cart rows, look up each product, and build the CartResponse
        return null;
    }

    // add additional methods here
}
