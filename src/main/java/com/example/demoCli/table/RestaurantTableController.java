package com.example.demoCli.table;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tables")
public class RestaurantTableController {

    private final RestaurantTableService tableService;

    public RestaurantTableController(RestaurantTableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping
    public ResponseEntity<RestaurantTableResponse> create(
            @RequestBody CreateRestaurantTableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tableService.create(request));
    }

    @GetMapping
    public List<RestaurantTableResponse> getAll() {
        return tableService.getAll();
    }

    @GetMapping("/{id}")
    public RestaurantTableResponse getById(@PathVariable Long id) {
        return tableService.getById(id);
    }

    @PatchMapping("/{id}/status")
    public RestaurantTableResponse updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateTableStatusRequest request) {
        return tableService.updateStatus(id, request.status());
    }
}
