package com.akshay.product.mapper;

import com.akshay.product.dtos.order.OrderResponseDTO;
import com.akshay.product.model.customerOrder.CustomerOrder;

public class OrderMapper {
    public static OrderResponseDTO mappedToOrderResponse(CustomerOrder customerOrder){
        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setId(customerOrder.getId());
        orderResponseDTO.setCurrency(customerOrder.getCurrency());
//        orderResponseDTO.setAmount(customerOrder.getAmount());
        orderResponseDTO.setPaymentStatus(customerOrder.getPaymentStatus());
        return orderResponseDTO;
    }
}
