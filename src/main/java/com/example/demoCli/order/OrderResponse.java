package com.example.demoCli.order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        Long tableId,
        String tableNumber,
        Integer partySize,
        OrderStatus status,
        BigDecimal subtotal,
        BigDecimal total,
        OffsetDateTime createdAt,
        List<OrderItemResponse> items) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getTable().getId(),
                order.getTable().getTableNumber(),
                order.getPartySize(),
                order.getStatus(),
                order.getSubtotal(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
