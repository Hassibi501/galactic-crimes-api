package org.yearup.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.dto.CartLine;
import org.yearup.dto.CartResponse;
import org.yearup.dto.OrderResponse;
import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ProductRepository productRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final BigDecimal convenienceFeeRate;

    public OrderService(
            OrderRepository orderRepository,
            OrderLineItemRepository orderLineItemRepository,
            ProductRepository productRepository,
            ShoppingCartService shoppingCartService,
            ProfileService profileService,
            // 0.00 on default, 0.10 on jabba (set in the properties files)
            @Value("${store.convenience-fee-rate:0.00}") BigDecimal convenienceFeeRate
    ) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.productRepository = productRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.convenienceFeeRate = convenienceFeeRate;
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

        // check every item first so nothing gets saved if one is short on stock
        for (CartLine cartLine : cartResponse.getItems().values()) {
            Product product = cartLine.getProduct();

            if (cartLine.getQuantity() > product.getStock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock for " + product.getName());
            }
        }

        Order order = new Order();
        BigDecimal shippingAmount = cartResponse.getTotal()
                .multiply(convenienceFeeRate)
                .setScale(2, RoundingMode.HALF_UP);
        order.setUserId(userId);
        order.setDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)); // matches MySQL DATETIME precision without nanoseconds
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(shippingAmount);
        Order savedOrder = orderRepository.save(order);

        List<OrderLineItem> orderLineItems = createOrderLineItems(cartResponse, savedOrder);
        List<OrderLineItem> savedOrderLineItems = orderLineItemRepository.saveAll(orderLineItems);

        for (CartLine cartLine : cartResponse.getItems().values()) {
            Product product = cartLine.getProduct();
            product.setStock(product.getStock() - cartLine.getQuantity());
            productRepository.save(product);
        }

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

        // 404 check has to come first or getUserId() throws a NPE
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }

        if (order.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this order");
        }

        List<OrderLineItem> orderLineItemList = orderLineItemRepository.findByOrderId(order.getOrderId());
        return OrderResponse.from(order, orderLineItemList);
    }

    // copy price at checkout so later price changes don't rewrite old orders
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
