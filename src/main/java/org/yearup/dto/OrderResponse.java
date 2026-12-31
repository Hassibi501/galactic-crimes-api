package org.yearup.dto;

import org.yearup.models.Order;
import org.yearup.models.OrderLineItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        int orderId,
        int userId,
        LocalDateTime date,
        String address,
        String city,
        String state,
        String zip,
        BigDecimal shippingAmount,
        List<OrderLineItem> lineItems
) {

    public static OrderResponse from(Order order, List<OrderLineItem> orderLineItems) {
        return new OrderResponse(
                order.getOrderId(),
                order.getUserId(),
                order.getDate(),
                order.getAddress(),
                order.getCity(),
                order.getState(),
                order.getZip(),
                order.getShippingAmount(),
                orderLineItems
        );
    }
}
