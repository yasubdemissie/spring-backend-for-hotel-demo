package com.example.demoCli.menu;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        Long categoryId,
        String name,
        BigDecimal price,
        boolean available) {

    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(
                item.getId(),
                item.getCategory().getId(),
                item.getName(),
                item.getPrice(),
                item.isAvailable());
    }
}
