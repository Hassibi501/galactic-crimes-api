package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.dto.CartLine;
import org.yearup.dto.CartResponse;
import org.yearup.dto.OrderResponse;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Profile;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(
            OrderRepository orderRepository,
            OrderLineItemRepository orderLineItemRepository,
            ShoppingCartService shoppingCartService,
            ProfileService profileService
    ) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    @Transactional
    public OrderResponse checkout(int userId) {
        CartResponse cartResponse = shoppingCartService.getByUserId(userId);

        if (cartResponse.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        Profile profile = profileService.getProfileByUserId(userId);

        if (profile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)); // matches MySQL DATETIME precision without nanoseconds
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(new BigDecimal("0.00"));

        Order savedOrder = orderRepository.save(order);

        List<OrderLineItem> orderLineItems = createOrderLineItems(cartResponse, savedOrder);
        List<OrderLineItem> savedOrderLineItems = orderLineItemRepository.saveAll(orderLineItems);

        shoppingCartService.delete(userId);

        return OrderResponse.from(savedOrder, savedOrderLineItems);
    }

    public List<OrderResponse> getByUserId(int userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        List<OrderResponse> orderResponseList = new ArrayList<>();

        for (Order order : orders) {
            List<OrderLineItem> orderLineItemList = orderLineItemRepository.findByOrderId(order.getOrderId());
            orderResponseList.add(OrderResponse.from(order, orderLineItemList));
        }

        return orderResponseList;
    }

    public OrderResponse getById(int userId, int orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }

        if (order.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this order");
        }

        List<OrderLineItem> orderLineItemList = orderLineItemRepository.findByOrderId(order.getOrderId());
        return OrderResponse.from(order, orderLineItemList);
    }

    private static List<OrderLineItem> createOrderLineItems(CartResponse cartResponse, Order savedOrder) {
        List<OrderLineItem> orderLineItems = new ArrayList<>();

        for (CartLine cartLine : cartResponse.getItems().values()) {
            OrderLineItem orderLineItem = new OrderLineItem();
            orderLineItem.setOrderId(savedOrder.getOrderId());
            orderLineItem.setProductId(cartLine.getProductId());
            orderLineItem.setSalesPrice(cartLine.getProduct().getPrice());
            orderLineItem.setQuantity(cartLine.getQuantity());
            orderLineItem.setDiscount(new BigDecimal("0.00"));
            orderLineItems.add(orderLineItem);
        }

        return orderLineItems;
    }
}
