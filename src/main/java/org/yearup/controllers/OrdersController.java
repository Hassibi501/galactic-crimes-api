package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.dto.OrderResponse;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrdersController {
    private final OrderService orderService;
    private final UserService userService;

    public OrdersController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("")
    public List<OrderResponse> getOrders(Principal principal) {
        int userId = getUserId(principal);
        return orderService.getByUserId(userId);
    }

    @GetMapping("{orderId}")
    public OrderResponse getOrderById(@PathVariable int orderId, Principal principal) {
        int userId = getUserId(principal);
        return orderService.getById(userId, orderId);
    }
    
    @PostMapping("")
    public ResponseEntity<OrderResponse> createOrder(Principal principal) {
        int userId = getUserId(principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(userId));
    }

    private int getUserId(Principal principal) {
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return user.getId();
    }
}
