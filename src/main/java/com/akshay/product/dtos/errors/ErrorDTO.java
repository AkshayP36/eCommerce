package com.akshay.product.dtos.errors;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ErrorDTO {
    //DTO's are designed to hold the data and not to perform any login on that data
    private String message;
}
