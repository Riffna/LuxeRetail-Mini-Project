
package com.luxeretail.inventory_service.service;

import com.luxeretail.inventory_service.entity.Product;
import com.luxeretail.inventory_service.repository.ProductRepository;
import com.luxeretail.inventory_service.controller.ProductController;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductController.ProductNotFoundException("Product not found"));

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStockQuantity(updatedProduct.getStockQuantity());

        return productRepository.save(existingProduct);
    }

    public Product reduceStock(Long id, Integer quantity) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductController.ProductNotFoundException("Product not found"));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        if (product.getStockQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock available");
        }

        product.setStockQuantity(
                product.getStockQuantity() - quantity
        );

        return productRepository.save(product);
    }

    // Restore stock when an order is cancelled
    public Product restoreStock(Long id, Integer quantity) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductController.ProductNotFoundException("Product not found"));

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        product.setStockQuantity(
                product.getStockQuantity() + quantity
        );

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
