package com.example.demoCli.menu;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @PostMapping("/menu-categories")
    public ResponseEntity<MenuCategoryResponse> createCategory(
            @RequestBody MenuCategoryRequest request) {
        MenuCategoryResponse response = menuService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/menu-categories")
    public List<MenuCategoryResponse> getCategories() {
        return menuService.getCategories();
    }

    @PostMapping("/menu-items")
    public ResponseEntity<MenuItemResponse> createItem(
            @RequestBody MenuItemRequest request) {
        MenuItemResponse response = menuService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/menu-items")
    public List<MenuItemResponse> getItems() {
        return menuService.getItems();
    }

    @GetMapping("/menu-items/{id}")
    public MenuItemResponse getItem(@PathVariable Long id) {
        return menuService.getItem(id);
    }

    @PutMapping("/menu-items/{id}")
    public MenuItemResponse updateItem(
            @PathVariable Long id,
            @RequestBody MenuItemRequest request) {
        return menuService.updateItem(id, request);
    }

    @DeleteMapping("/menu-items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        menuService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
