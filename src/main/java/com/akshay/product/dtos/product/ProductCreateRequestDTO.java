package com.akshay.product.dtos.product;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateRequestDTO {

    @NotBlank(message = "This is required")
    private String title;

    @NotNull(message = "price is required")
    @DecimalMin(value = "5.0", message = "Price must be >= 5")
    @Digits(integer = 10, fraction = 2, message = "Max 2 decimal places allowed")
    private BigDecimal price;

    @NotNull(message = "stock quantity required")
    @Min(value = 0, message = "stock can't be negative")
    private Long stockQuantity;

    private String description;

    @NotBlank(message = "Category is required")
    private String categoryTitle;

    private String imageUrl;

    private UUID idempotencyKey;
}
