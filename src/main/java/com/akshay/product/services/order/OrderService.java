package com.akshay.product.services.order;

import com.akshay.product.dtos.order.OrderCreateRequestDTO;
import com.akshay.product.dtos.order.OrderResponseDTO;
import com.akshay.product.dtos.order.OrderUpdateRequestDTO;
import com.akshay.product.exceptions.OrderException;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderService {

    public OrderResponseDTO getAOrder(Long id) throws OrderException;
    public Page<OrderResponseDTO> getOrderList(int pageSize, int pageNumber, String fieldName, String sortDir);
    public OrderResponseDTO createAOrder(OrderCreateRequestDTO orderCreateRequestDTO);
    public OrderResponseDTO updateAOrder(Long id, OrderUpdateRequestDTO orderUpdateRequestDTO) throws OrderException;
    public boolean deleteAOrder(Long id) throws OrderException;
}
