package com.akshay.product.dtos.order;

import com.akshay.product.model.customerOrder.OrderItem;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateRequestDTO {

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "5.0", message = "Price must be >= 5")
    @Digits(integer = 10, fraction = 2, message = "Max 2 decimal places allowed")
    private BigDecimal totalAmount;

    @NotBlank(message = "payment status required")
    private String paymentStatus;

    @NotBlank(message = "order status is required")
    private String orderStatus;

    @NotEmpty(message = "Order must have atlest one order item")
    private List<OrderItem> orderItemList;

    private UUID idempotencyKey;

}
