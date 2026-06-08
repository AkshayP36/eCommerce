package com.akshay.product.controllers.order;

import com.akshay.product.dtos.ApiResponse;
import com.akshay.product.dtos.order.OrderCreateRequestDTO;
import com.akshay.product.dtos.order.OrderResponseDTO;
import com.akshay.product.dtos.order.OrderUpdateRequestDTO;
import com.akshay.product.exceptions.OrderException;
import com.akshay.product.services.order.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/ecommerce/order")
public class OrderController_DB {

    private final OrderService orderService;
    public OrderController_DB(OrderService orderService){
        this.orderService = orderService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponseDTO>> getAOrder(@PathVariable("id") Long id) throws OrderException {
        OrderResponseDTO orderResponseDTO = orderService.getAOrder(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(orderResponseDTO, "ORDER FOUND", 200));
    }

    @GetMapping("/")
    public ResponseEntity<ApiResponse<Page<OrderResponseDTO>>> getAllOrders(@RequestParam("pageSize") int pageSize, @RequestParam("pageNumber") int pageNumber,
                                                                            @RequestParam("fieldName") String fieldName, @RequestParam("sortDir") String sortDir){

        if(pageSize<0 || pageSize>50) pageSize = 10;
        if(pageNumber<0) pageNumber = 0;
        List<String> allowedFieldNameList = List.of("id", "currency", "amount");
        if(!allowedFieldNameList.contains(fieldName)){
            fieldName = "id";
        }

        if(!sortDir.equalsIgnoreCase("asc") && !sortDir.equalsIgnoreCase("desc")) {
            sortDir = "asc";
        }

        Page<OrderResponseDTO> orderResponseDTOPage = orderService.getOrderList(pageSize, pageNumber, fieldName, sortDir);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(orderResponseDTOPage, "ORDERS FOUND", 200));

    }



    @PostMapping("/")
    public ResponseEntity<ApiResponse<OrderResponseDTO>> createAOrder(@Valid @RequestBody OrderCreateRequestDTO request){
        OrderResponseDTO orderResponseDTO = orderService.createAOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(orderResponseDTO, "ORDER CREATED", 200));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponseDTO>> updateAOrder(@PathVariable("id")Long id, @Valid @RequestBody OrderUpdateRequestDTO request) throws OrderException {
        OrderResponseDTO orderResponseDTO = orderService.updateAOrder(id, request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponse<>(orderResponseDTO, "ORDER UPDATED", 200));
    }
}
