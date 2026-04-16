package com.searchplatform.productservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    private UUID id;

    private String sku;
    private String name;
    private String description;
    private String brandName;
    private String categoryName;
    private Double price;
    private Double rating;
}