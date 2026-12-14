
package com.luxeretail.order_service.controller;

import com.luxeretail.order_service.entity.CustomerOrder;
import com.luxeretail.order_service.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<CustomerOrder> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public CustomerOrder getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder createOrder(
            @Valid @RequestBody CustomerOrder order) {
        return orderService.createOrder(order);
    }

    // Cancel an order and restore inventory stock
    @PutMapping("/{id}/cancel")
    public CustomerOrder cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }

    // Handle invalid order requests
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(IllegalArgumentException ex) {
        return ex.getMessage();
    }
}
