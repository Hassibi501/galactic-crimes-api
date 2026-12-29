package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.dto.CartLine;
import org.yearup.dto.CartResponse;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.repository.CartItemRepository;

import java.util.List;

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
        CartResponse cartResponse = new CartResponse();
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);

        for (CartItem cartItem : cartItems) {
            Product product = productService.getById(cartItem.getProductId());

            if (product == null) {
                continue;
            }

            CartLine cartLine = new CartLine();
            cartLine.setProduct(product);
            cartLine.setQuantity(cartItem.getQuantity());

            cartResponse.add(cartLine);
        }

        return cartResponse;
    }

    public CartResponse addProductToCart(int userId, int productId) {
        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);

        if (existingCartItem == null) {
            CartItem newCartItem = new CartItem();
            newCartItem.setUserId(userId);
            newCartItem.setProductId(productId);
            newCartItem.setQuantity(1);
            cartItemRepository.save(newCartItem);
        } else {
            existingCartItem.setQuantity(existingCartItem.getQuantity() + 1);
            cartItemRepository.save(existingCartItem);
        }

        return getByUserId(userId);
    }
}
