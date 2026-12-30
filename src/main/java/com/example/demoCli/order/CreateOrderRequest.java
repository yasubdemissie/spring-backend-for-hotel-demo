package com.example.demoCli.order;

import java.util.List;

public record CreateOrderRequest(
        Long tableId,
        Integer partySize,
        List<OrderItemRequest> items) {
}
