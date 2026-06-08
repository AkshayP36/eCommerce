package com.akshay.product.dtos.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateRequestDTO {
    @NotBlank(message = "this is required")
    private String title;
    private String description;

    @NotNull(message = "price is required")
    @DecimalMin(value = "5.0", message = "Price must be >= 5")
    @Digits(integer = 10, fraction = 2, message = "Max 2 decimal places allowed")
    private BigDecimal price;

    @NotBlank(message = "Category is required")
    private String category;

    private String imageUrl;
    private Long version;
}
