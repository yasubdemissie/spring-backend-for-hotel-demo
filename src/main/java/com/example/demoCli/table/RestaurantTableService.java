package com.example.demoCli.table;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RestaurantTableService {

    private final RestaurantTableRepository tableRepository;

    public RestaurantTableService(RestaurantTableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    @Transactional
    public RestaurantTableResponse create(CreateRestaurantTableRequest request) {
        String tableNumber = requireText(request.tableNumber(), "Table number");
        Integer capacity = requirePositive(request.seatingCapacity(), "Seating capacity");
        Integer row = requireNonNegative(request.rowPosition(), "Row position");
        Integer column = requireNonNegative(request.columnPosition(), "Column position");

        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(tableNumber);
        table.setSeatingCapacity(capacity);
        table.setRowPosition(row);
        table.setColumnPosition(column);
        return RestaurantTableResponse.from(tableRepository.save(table));
    }

    @Transactional(readOnly = true)
    public List<RestaurantTableResponse> getAll() {
        return tableRepository.findAll().stream()
                .map(RestaurantTableResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantTableResponse getById(Long id) {
        return RestaurantTableResponse.from(findTable(id));
    }

    @Transactional
    public RestaurantTableResponse updateStatus(Long id, TableStatus status) {
        if (status == null) {
            throw badRequest("Table status is required");
        }
        RestaurantTable table = findTable(id);
        table.setStatus(status);
        table.markUpdated();
        return RestaurantTableResponse.from(tableRepository.save(table));
    }

    private RestaurantTable findTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Table not found: " + id));
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw badRequest(fieldName + " is required");
        }
        return value.trim();
    }

    private Integer requirePositive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw badRequest(fieldName + " must be greater than zero");
        }
        return value;
    }

    private Integer requireNonNegative(Integer value, String fieldName) {
        if (value == null || value < 0) {
            throw badRequest(fieldName + " cannot be negative");
        }
        return value;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
