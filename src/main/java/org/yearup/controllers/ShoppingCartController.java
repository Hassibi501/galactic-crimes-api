package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.dto.CartResponse;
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

        return ResponseEntity.status(HttpStatus.CREATED).body(shoppingCartService.addProductToCart(userId, productId));
    }


    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    // the BODY should be an UpdateQuantityRequest - quantity is the only value that will be updated; return the CartResponse (200 OK)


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
