package com.akshay.product.services.order;

import com.akshay.product.constants.CacheTypes;
import com.akshay.product.dtos.order.OrderCreateRequestDTO;
import com.akshay.product.dtos.order.OrderResponseDTO;
import com.akshay.product.dtos.order.OrderUpdateRequestDTO;
import com.akshay.product.exceptions.OrderException;
import com.akshay.product.mapper.OrderMapper;
import com.akshay.product.model.customerOrder.CustomerOrder;
import com.akshay.product.repositories.orders.OrderRepository;
import com.akshay.product.services.cache.CacheService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

import static com.akshay.product.constants.CacheConstants.*;
import static com.akshay.product.mapper.OrderMapper.mappedToOrderResponse;


@Service
public class OrderServiceDB implements OrderService {
    private final CacheService cacheService;
    private final OrderRepository orderRepository;

    public OrderServiceDB(CacheService cacheService, OrderRepository orderRepository) {
        this.cacheService = cacheService;
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderResponseDTO getAOrder(Long id) throws OrderException {
        String orderKey = ORDER_KEY_PREFIX+id;

        //check cache available
        OrderResponseDTO orderAvailable = cacheService.get(orderKey, OrderResponseDTO.class, CacheTypes.ORDER.name());
        if(orderAvailable!=null){
            //cache HIT
            return orderAvailable;
        }
        //else cache miss, call DB
        String lockKey = "LOCK::ORDER::"+id;
        boolean lockAcquired = cacheService.acquireLock(lockKey, Duration.ofSeconds(10));
        if(lockAcquired){
            try{
                CustomerOrder customerOrder = orderRepository.findById(id).orElseThrow(()-> new OrderException("Order Not Found"));
                OrderResponseDTO orderResponseDTO = mappedToOrderResponse(customerOrder);
                cacheService.set(orderKey, orderResponseDTO, Duration.ofMinutes(10));
                return orderResponseDTO;
            }finally {
                cacheService.releaseLock(lockKey);

            }

        }else{
            try{
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            OrderResponseDTO retryCache = cacheService.get(orderKey, OrderResponseDTO.class, CacheTypes.ORDER.name());
            if(retryCache != null){
                //cache rebuild done
                return retryCache;
            }
            throw new OrderException("Please retry, cache is rebuilding");
        }

    }

    @Override
    public Page<OrderResponseDTO> getOrderList(int pageSize, int pageNumber, String fieldName, String sortDir) {
        String key = String.format(ORDER_KEY_PREFIX + "%d::%d::%s::%s", pageNumber, pageSize, fieldName, sortDir);
        List<OrderResponseDTO> cachedOrderList = cacheService.get(key, List.class, CacheTypes.ORDER.name());
        if(cachedOrderList!=null){
            //cache hit
            return new PageImpl<>(cachedOrderList, PageRequest.of(pageNumber, pageSize), cachedOrderList.size());
        }

        //Else Cache miss and search in DB
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(fieldName).descending()
                : Sort.by(fieldName).ascending();

        Page<CustomerOrder> orders = orderRepository.findAll(PageRequest.of(pageNumber, pageSize, sort));

        Page<OrderResponseDTO> orderResponse = orders.map(OrderMapper::mappedToOrderResponse);
        cacheService.set(key, orderResponse.getContent(), ORDER_TTL);
        return orderResponse;
    }

    @Override
    public OrderResponseDTO createAOrder(OrderCreateRequestDTO orderCreateRequestDTO) {

        CustomerOrder customerOrder = new CustomerOrder();
//        customerOrder.setAmount(orderCreateRequestDTO.getAmount());
        //we should not pass amount received from customer, we should calculate based on price of product in backend
        //calculate total amount


        customerOrder.setCurrency(orderCreateRequestDTO.getCurrency());
        customerOrder.setPaymentStatus(orderCreateRequestDTO.getPaymentStatus());
        customerOrder.setOrderStatus(orderCreateRequestDTO.getOrderStatus());
        customerOrder.setTotalAmount(orderCreateRequestDTO.getTotalAmount());
        customerOrder.setOrderItemList(orderCreateRequestDTO.getOrderItemList());

        CustomerOrder newCustomerOrder = orderRepository.save(customerOrder);

        //Convert to DTO
        OrderResponseDTO orderResponseDTO = mappedToOrderResponse(newCustomerOrder);
        //store in Cache
        String orderKey = ORDER_KEY_PREFIX + newCustomerOrder.getId();
        cacheService.set(orderKey, orderResponseDTO, Duration.ofMinutes(10));
        return orderResponseDTO;
    }

    @Override
    public OrderResponseDTO updateAOrder(Long id, OrderUpdateRequestDTO orderUpdateRequestDTO) throws OrderException {
        String orderKey = ORDER_KEY_PREFIX + orderUpdateRequestDTO.getId();

        //invalidate cache
        cacheService.delete(orderKey);

        CustomerOrder customerOrder = orderRepository.findById(id).orElseThrow(()-> new OrderException("ORDER NOT FOUND FOR ID"+id));
//        customerOrder.setAmount(orderUpdateRequestDTO.getAmount());

        customerOrder.setPaymentStatus(orderUpdateRequestDTO.getPaymentStatus());
        customerOrder.setCurrency(orderUpdateRequestDTO.getCurrency());
        CustomerOrder updatedCustomerOrder = orderRepository.save(customerOrder);

        //convert Entity to DTO
        OrderResponseDTO updatedOrderDTO = mappedToOrderResponse(updatedCustomerOrder);
        //update new cache in system
        cacheService.set(orderKey, updatedOrderDTO, Duration.ofMinutes(10));
        return updatedOrderDTO;

    }

    @Override
    public boolean deleteAOrder(Long id) throws OrderException {
        String orderKey = ORDER_KEY_PREFIX + id;

        //check if order exists in cache to delete
        OrderResponseDTO existingOrder = cacheService.get(orderKey, OrderResponseDTO.class, CacheTypes.ORDER.name());
        cacheService.delete(orderKey);

        //check if order exists in DB
        CustomerOrder availableCustomerOrder = orderRepository.findById(id).orElseThrow(()-> new OrderException("ORDER DOESN'T EXISTS"));

        orderRepository.delete(availableCustomerOrder);
        return true;
    }
}
