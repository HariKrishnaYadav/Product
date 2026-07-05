package com.hky.product.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
public record Product(
        @Id String id,
        String name,
        String description,
        Double price,
        Integer quantity,
        String category
) {
}