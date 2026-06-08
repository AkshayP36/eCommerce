package com.akshay.product.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse <T>{
    private T data;
    private String message;
    private int status;

//    public ApiResponse(T data, String message, int status) {
//        this.data = data;
//        this.message = message;
//        this.status = status;
//    }
}
