package com.example.demoCli.table;

import java.time.OffsetDateTime;

public record RestaurantTableResponse(
        Long id,
        String tableNumber,
        Integer seatingCapacity,
        Integer rowPosition,
        Integer columnPosition,
        TableStatus status,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static RestaurantTableResponse from(RestaurantTable table) {
        return new RestaurantTableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getSeatingCapacity(),
                table.getRowPosition(),
                table.getColumnPosition(),
                table.getStatus(),
                table.isActive(),
                table.getCreatedAt(),
                table.getUpdatedAt());
    }
}
