package com.akshay.product.exceptions;

public class ProductExceptions extends Exception{
    //This is NOT constructor overriding, this is just custom constructor overloading
    public ProductExceptions(String message){
        super(message);
    }
}
