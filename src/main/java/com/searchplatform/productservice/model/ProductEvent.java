package com.searchplatform.productservice.model;

import lombok.*;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductEvent {
    private String eventId;
    private String eventType;
    private Long productId;
    private String name;
    private String brand;
    private String category;
    private String description;
    private Double price;
    private String timestamp;
}
