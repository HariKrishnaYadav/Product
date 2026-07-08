package com.hky.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ProductRequest {

        private String id;

        @NotBlank(message = "Product name is required")
        private String name;

        @NotBlank(message = "Product description is required")
        private String description;

        @NotNull(message = "Price is required")
        @Min(value = 1, message = "Price must be greater than 0")
        private Double price;

        @NotNull(message = "Quantity is required")
        @Min(value = 0, message = "Quantity cannot be negative")
        private Integer quantity;

        @NotBlank(message = "Category is required")
        private String category;
}