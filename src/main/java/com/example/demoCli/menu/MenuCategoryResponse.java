package com.example.demoCli.menu;

public record MenuCategoryResponse(Long id, String name) {

    public static MenuCategoryResponse from(MenuCategory category) {
        return new MenuCategoryResponse(category.getId(), category.getName());
    }
}
