
package com.luxeretail.order_service.service;

import com.luxeretail.order_service.entity.CustomerOrder;
import com.luxeretail.order_service.repository.OrderRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestClient restClient;

    public OrderService(
            OrderRepository orderRepository,
            @Value("${inventory.service.url:http://localhost:8080}")
            String inventoryServiceUrl) {

        this.orderRepository = orderRepository;
        this.restClient = RestClient.create(inventoryServiceUrl);
    }

    public List<CustomerOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<CustomerOrder> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public CustomerOrder createOrder(CustomerOrder order) {

        // Step 1: Get product details from Inventory Service
        ProductResponse product = restClient.get()
                .uri("/api/products/{id}", order.getProductId())
                .retrieve()
                .body(ProductResponse.class);

        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        // Step 2: Check available stock
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        if (product.stockQuantity == null ||
                product.stockQuantity < order.getQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock available");
        }

        // Step 3: Calculate total price
        BigDecimal total = product.price.multiply(
                BigDecimal.valueOf(order.getQuantity())
        );

        order.setTotalPrice(total);

        // Step 4: Reduce inventory stock
        restClient.put()
                .uri("/api/products/{id}/reduce-stock?quantity={quantity}",
                        order.getProductId(), order.getQuantity())
                .retrieve()
                .toBodilessEntity();

        // Step 5: Save confirmed order
        order.setStatus("CONFIRMED");

        return orderRepository.save(order);
    }

    // Cancel an order and restore the inventory stock
    public CustomerOrder cancelOrder(Long id) {

        // Step 1: Find the order
        CustomerOrder order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        // Step 2: Check whether the order can be cancelled
        if (!"CONFIRMED".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException(
                    "Only confirmed orders can be cancelled");
        }

        // Step 3: Restore the product stock in Inventory Service
        restClient.put()
                .uri("/api/products/{id}/restore-stock?quantity={quantity}",
                        order.getProductId(), order.getQuantity())
                .retrieve()
                .toBodilessEntity();

        // Step 4: Update the order status
        order.setStatus("CANCELLED");

        return orderRepository.save(order);
    }

    // Product information received from Inventory Service
    public static class ProductResponse {

        public Long id;
        public String name;
        public BigDecimal price;
        public Integer stockQuantity;
    }
}
