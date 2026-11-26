package pl.beerclub.beer_club.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.beerclub.beer_club.dto.CreateOrderRequest;
import pl.beerclub.beer_club.dto.OrderResponseDto;
import pl.beerclub.beer_club.dto.UpdateOrderStatusRequest;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.service.OrderService;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/orders", "/api/orders"})
@Tag(name = "Orders", description = "Endpoints for placing, retrieving, and updating beer club orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Create order", description = "Place a new order containing one or more beers")
    public ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponseDto createdOrder = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID", description = "Retrieve complete details of a specific order by ID")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable String id) {
        OrderResponseDto order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    @Operation(summary = "List orders", description = "Retrieve list of all orders, optionally filtered by status")
    public ResponseEntity<List<OrderResponseDto>> getOrders(@RequestParam(required = false) OrderStatus status) {
        if (status != null) {
            return ResponseEntity.ok(orderService.getOrdersByStatus(status));
        }
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status", description = "Transition an order to a new status (e.g. IN_PROGRESS, READY, COMPLETED, CANCELLED)")
    public ResponseEntity<OrderResponseDto> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        OrderResponseDto updatedOrder = orderService.updateOrderStatus(id, request.status());
        return ResponseEntity.ok(updatedOrder);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status (PUT alternative)", description = "Alternative PUT endpoint to transition order status")
    public ResponseEntity<OrderResponseDto> updateOrderStatusPut(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        OrderResponseDto updatedOrder = orderService.updateOrderStatus(id, request.status());
        return ResponseEntity.ok(updatedOrder);
    }
}
