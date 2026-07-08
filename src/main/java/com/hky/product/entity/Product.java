package com.hky.product.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
@Document(collection = "product")
public class Product {

    @Id
    private String id;

    private String name;

    private String description;

    private Double price;

    private Integer quantity;

    private String category;
}