package com.akshay.product.mapper;

import com.akshay.product.dtos.product.ProductResponseDTO;
import com.akshay.product.model.product.Product;

public class ProductMapper {
    public static ProductResponseDTO mapToResponse(Product product){
        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setId(product.getId());
        productResponseDTO.setTitle(product.getTitle());
        productResponseDTO.setPrice(product.getPrice());
        productResponseDTO.setDescription(product.getDescription());
        productResponseDTO.setImageUrl(product.getImageUrl());
        productResponseDTO.setVersion(product.getVersion());
        productResponseDTO.setCategory(product.getCategory() !=null ? product.getCategory().getTitle() : null);
        return productResponseDTO;
    }
}
