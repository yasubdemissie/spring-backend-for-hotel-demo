package com.example.demoCli.table;

public record CreateRestaurantTableRequest(
        String tableNumber,
        Integer seatingCapacity,
        Integer rowPosition,
        Integer columnPosition) {
}
