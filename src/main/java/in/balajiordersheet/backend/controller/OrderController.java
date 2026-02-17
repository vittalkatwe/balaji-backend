package in.balajiordersheet.backend.controller;

import in.balajiordersheet.backend.Entity.OrderStatus;
import in.balajiordersheet.backend.model.*;
import in.balajiordersheet.backend.model.order.CreateOrderDto;
import in.balajiordersheet.backend.model.order.OrderResponseDto;
import in.balajiordersheet.backend.model.order.OrderStatisticsDto;
import in.balajiordersheet.backend.model.order.UpdateOrderStatus;
import in.balajiordersheet.backend.service.JwtService;
import in.balajiordersheet.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:4200"})
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtService jwtService;

    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody CreateOrderDto createOrderDto,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            OrderResponseDto order = orderService.createOrder(createOrderDto, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order created successfully");
            response.put("order", order);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to create order: " + e.getMessage())
            );
        }
    }

    /**
     * Get order by ID
     * GET /api/v1/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            OrderResponseDto order = orderService.getOrderById(id, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("order", order);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("success", false, "error", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch order")
            );
        }
    }

    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(@RequestHeader("Authorization") String authHeader) {
        try {
            String email = extractEmailFromToken(authHeader);
            List<OrderResponseDto> orders = orderService.getUserOrders(email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch orders")
            );
        }
    }

    /**
     * Get user orders with pagination
     * GET /api/v1/orders/my-orders/paginated?page=0&size=10
     */
    @GetMapping("/my-orders/paginated")
    public ResponseEntity<?> getMyOrdersPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            Page<OrderResponseDto> orders = orderService.getUserOrdersPaginated(email, page, size);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders.getContent());
            response.put("currentPage", orders.getNumber());
            response.put("totalPages", orders.getTotalPages());
            response.put("totalItems", orders.getTotalElements());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch orders")
            );
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getAllOrders(@RequestHeader("Authorization") String authHeader) {
        try {
            String email = extractEmailFromToken(authHeader);
            List<OrderResponseDto> orders = orderService.getAllOrders(email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    Map.of("success", false, "error", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch orders")
            );
        }
    }

    /**
     * Get orders by status
     * GET /api/v1/orders/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getOrdersByStatus(
            @PathVariable OrderStatus status,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            List<OrderResponseDto> orders = orderService.getOrdersByStatus(status, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());
            response.put("status", status);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch orders")
            );
        }
    }

    /**
     * Update order status
     * PATCH /api/v1/orders/{id}/status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody UpdateOrderStatus updateDto,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            OrderResponseDto order = orderService.updateOrderStatus(id, updateDto, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order status updated successfully");
            response.put("order", order);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "error", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to update order status")
            );
        }
    }

    /**
     * Update order
     * PUT /api/v1/orders/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(
            @PathVariable Long id,
            @RequestBody CreateOrderDto updateDto,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            OrderResponseDto order = orderService.updateOrder(id, updateDto, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order updated successfully");
            response.put("order", order);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "error", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to update order")
            );
        }
    }

    /**
     * Delete order
     * DELETE /api/v1/orders/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            orderService.deleteOrder(id, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order deleted successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("success", false, "error", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to delete order")
            );
        }
    }

    /**
     * Search orders by customer name
     * GET /api/v1/orders/search?custName=John
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchOrders(
            @RequestParam String custName,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            List<OrderResponseDto> orders = orderService.searchOrdersByCustomerName(custName, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());
            response.put("searchTerm", custName);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to search orders")
            );
        }
    }

    /**
     * Get orders by date range
     * GET /api/v1/orders/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
     */
    @GetMapping("/date-range")
    public ResponseEntity<?> getOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String email = extractEmailFromToken(authHeader);
            List<OrderResponseDto> orders = orderService.getOrdersByDateRange(startDate, endDate, email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());
            response.put("startDate", startDate);
            response.put("endDate", endDate);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch orders")
            );
        }
    }

    /**
     * Get order statistics
     * GET /api/v1/orders/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getOrderStatistics(@RequestHeader("Authorization") String authHeader) {
        try {
            String email = extractEmailFromToken(authHeader);
            OrderStatisticsDto stats = orderService.getOrderStatistics(email);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("statistics", stats);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of("success", false, "error", "Failed to fetch statistics")
            );
        }
    }

    /**
     * Extract email from Authorization header
     */
    private String extractEmailFromToken(String authHeader) {
        String token = authHeader.substring(7);
        return jwtService.extractUsername(token);
    }
}