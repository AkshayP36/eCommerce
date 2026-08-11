package com.akshay.product.dtos.emails;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailRequestDto {

    private String to;
    private String from;
    private String subject;
    private String body;


}
