package com.example.demoCli.order;

import com.example.demoCli.menu.MenuItem;
import com.example.demoCli.menu.MenuItemRepository;
import com.example.demoCli.table.RestaurantTable;
import com.example.demoCli.table.RestaurantTableRepository;
import com.example.demoCli.table.TableStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantTableRepository tableRepository;

    public OrderService(
            OrderRepository orderRepository,
            MenuItemRepository menuItemRepository,
            RestaurantTableRepository tableRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if (request == null) {
            throw badRequest("Order request is required");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw badRequest("At least one order item is required");
        }
        if (request.tableId() == null) {
            throw badRequest("Table ID is required");
        }
        if (request.partySize() == null || request.partySize() <= 0) {
            throw badRequest("Party size must be greater than zero");
        }

        RestaurantTable table = tableRepository.findById(request.tableId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Table not found: " + request.tableId()));
        if (!table.isActive()) {
            throw badRequest("Table is inactive");
        }
        if (table.getStatus() == TableStatus.OUT_OF_SERVICE) {
            throw badRequest("Table is out of service");
        }
        if (request.partySize() > table.getSeatingCapacity()) {
            throw badRequest("Party size exceeds table seating capacity");
        }

        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setTable(table);
        order.setPartySize(request.partySize());
        for (OrderItemRequest itemRequest : request.items()) {
            addItem(order, itemRequest);
        }
        recalculate(order);
        table.setStatus(TableStatus.OCCUPIED);
        table.markUpdated();
        tableRepository.save(table);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return OrderResponse.from(findOrder(id));
    }
    
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional
    public OrderResponse addItem(Long orderId, OrderItemRequest request) {
        Order order = findOrder(orderId);
        if (order.getStatus() == OrderStatus.COMPLETED
                || order.getStatus() == OrderStatus.CANCELLED) {
            throw badRequest("Cannot add items to a completed or cancelled order");
        }
        addItem(order, request);
        recalculate(order);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus status) {
        if (status == null) {
            throw badRequest("Order status is required");
        }

        Order order = findOrder(orderId);
        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);
        synchronizeTableStatus(order.getTable());
        return OrderResponse.from(savedOrder);
    }

    private void addItem(Order order, OrderItemRequest request) {
        if (request.menuItemId() == null) {
            throw badRequest("Menu item ID is required");
        }
        if (request.quantity() == null || request.quantity() <= 0) {
            throw badRequest("Quantity must be greater than zero");
        }

        MenuItem menuItem = menuItemRepository.findById(request.menuItemId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Menu item not found: " + request.menuItemId()));

        if (!menuItem.isAvailable()) {
            throw badRequest("Menu item is not available");
        }

        OrderItem item = new OrderItem();
        item.setMenuItem(menuItem);
        item.setQuantity(request.quantity());
        item.setUnitPrice(menuItem.getPrice());
        item.setLineTotal(menuItem.getPrice().multiply(BigDecimal.valueOf(request.quantity())));
        order.addItem(item);
    }

    private void recalculate(Order order) {
        BigDecimal subtotal = order.getItems().stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setSubtotal(subtotal);
        order.setTotal(subtotal);
    }

    private void synchronizeTableStatus(RestaurantTable table) {
        boolean hasActiveOrder = orderRepository.existsByTableIdAndStatusIn(
                table.getId(),
                List.of(
                        OrderStatus.PENDING,
                        OrderStatus.CONFIRMED,
                        OrderStatus.PREPARING,
                        OrderStatus.READY));
        table.setStatus(hasActiveOrder ? TableStatus.OCCUPIED : TableStatus.AVAILABLE);
        table.markUpdated();
        tableRepository.save(table);
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found: " + id));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

}
