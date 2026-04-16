package com.searchplatform.productservice.service;

import com.searchplatform.productservice.kafka.*;
import com.searchplatform.productservice.model.Product;
import com.searchplatform.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductEventProducer producer;

    public ProductService(ProductRepository repository, ProductEventProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    public Product createProduct(Product product) {

        product.setId(UUID.randomUUID());
        repository.save(product);

        ProductCreatedEvent event = new ProductCreatedEvent(
                "ProductCreated",
                "v1",
                new ProductCreatedEvent.ProductData(
                        product.getId(),
                        product.getSku(),
                        product.getName(),
                        product.getDescription(),
                        product.getBrandName(),
                        product.getCategoryName(),
                        product.getPrice(),
                        product.getRating()
                )
        );

        System.out.println("About to publish ProductCreatedEvent for productId = " + product.getId());
        producer.publishProductCreated(event);

        return product;
    }
}