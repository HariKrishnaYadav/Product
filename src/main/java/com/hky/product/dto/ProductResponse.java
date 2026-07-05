package com.hky.product.dto;

import lombok.*;

@Data
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Setter
@Getter
public class ProductResponse {

    private String id;
    private String name;
    private String description;
    private Double price;
    private Integer quantity;
    private String category;


}