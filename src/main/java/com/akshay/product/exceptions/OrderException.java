package com.akshay.product.exceptions;

import org.springframework.web.bind.annotation.ExceptionHandler;

public class OrderException extends Exception{
    public OrderException(String message){
        super(message);
    }
}
