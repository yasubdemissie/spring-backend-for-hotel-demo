package com.example.demoCli.menu;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;

    public MenuService(
            MenuCategoryRepository categoryRepository,
            MenuItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public MenuCategoryResponse createCategory(MenuCategoryRequest request) {
        String name = requireText(request.name(), "Category name");
        MenuCategory category = new MenuCategory();
        category.setName(name);
        return MenuCategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<MenuCategoryResponse> getCategories() {
        return categoryRepository.findAll().stream()
                .map(MenuCategoryResponse::from)
                .toList();
    }

    @Transactional
    public MenuItemResponse createItem(MenuItemRequest request) {
        MenuItem item = new MenuItem();
        applyItemValues(item, request);
        return MenuItemResponse.from(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getItems() {
        return itemRepository.findAll().stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MenuItemResponse getItem(Long id) {
        return MenuItemResponse.from(findItem(id));
    }

    @Transactional
    public MenuItemResponse updateItem(Long id, MenuItemRequest request) {
        MenuItem item = findItem(id);
        applyItemValues(item, request);
        return MenuItemResponse.from(itemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw itemNotFound(id);
        }
        itemRepository.deleteById(id);
    }

    private MenuItem findItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> itemNotFound(id));
    }

    private void applyItemValues(MenuItem item, MenuItemRequest request) {
        if (request.categoryId() == null) {
            throw badRequest("Category ID is required");
        }

        MenuCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found: " + request.categoryId()));

        String name = requireText(request.name(), "Menu item name");
        BigDecimal price = requirePrice(request.price());

        item.setCategory(category);
        item.setName(name);
        item.setPrice(price);
        item.setAvailable(request.available() == null || request.available());
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw badRequest(fieldName + " is required");
        }
        return value.trim();
    }

    private BigDecimal requirePrice(BigDecimal price) {
        if (price == null) {
            throw badRequest("Price is required");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw badRequest("Price cannot be negative");
        }
        return price;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException itemNotFound(Long id) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Menu item not found: " + id);
    }
}
