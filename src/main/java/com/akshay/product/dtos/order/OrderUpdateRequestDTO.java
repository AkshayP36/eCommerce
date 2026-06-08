package com.akshay.product.dtos.order;


import com.akshay.product.model.customerOrder.OrderItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderUpdateRequestDTO {

    @NotBlank(message = "Order Id required of existing order to update")
    private Long id;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "5.0", message = "Price must be >= 5")
    @Digits(integer = 10, fraction = 2, message = "Max 2 decimal places allowed")
    private BigDecimal amount;

    @NotBlank(message = "payment status required")
    private String paymentStatus;

    @NotBlank(message = "orderStatus is required")
    private String orderStatus;

    @NotBlank(message = "an order must contain atleast a orderItem")
    private List<OrderItem> orderItemList;

    private Long version;
}
