package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.dto.CartResponse;
import org.yearup.dto.UpdateQuantityRequest;
import org.yearup.models.Product;
import org.yearup.models.User;
import org.yearup.service.ProductService;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;
    private final ProductService productService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService, ProductService productService) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
        this.productService = productService;
    }

    @GetMapping("")
    public CartResponse getCart(Principal principal) {
        int userId = getUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }

    @PostMapping("/products/{productId}")
    public ResponseEntity<CartResponse> addProductToCart(@PathVariable int productId, Principal principal) {
        int userId = getUserId(principal);

        Product product = productService.getById(productId);

        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(shoppingCartService.create(userId, productId));
    }

    @PutMapping("/products/{productId}")
    public CartResponse updateCartItemQuantity(@PathVariable int productId, Principal principal, @RequestBody UpdateQuantityRequest request) {
        int userId = getUserId(principal);

        if (request == null || request.quantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");
        }

        CartResponse cartResponse = shoppingCartService.update(userId, productId, request.quantity());

        if (cartResponse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        return cartResponse;
    }


    // add a DELETE method to clear all products from the current user's cart
    // https://localhost:8080/cart  - return the (now empty) CartResponse so the front end can refresh it (200 OK)

    private int getUserId(Principal principal) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return user.getId();
    }
}
