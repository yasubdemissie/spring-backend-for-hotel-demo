package com.example.demoCli.menu;

import java.math.BigDecimal;

public record MenuItemRequest(
        Long categoryId,
        String name,
        BigDecimal price,
        Boolean available) {
}
