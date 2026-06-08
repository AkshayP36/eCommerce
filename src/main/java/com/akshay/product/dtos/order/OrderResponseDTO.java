package com.akshay.product.dtos.order;

import com.akshay.product.model.customerOrder.OrderItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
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
public class OrderResponseDTO {
    public Long id;
    public String currency;
    public BigDecimal amount;
    public String paymentStatus;
    private List<OrderItem> orderItemList;
    private String orderStatus;
}
