package com.akshay.product.services.product;

import com.akshay.product.dtos.product.ProductCreateRequestDTO;
import com.akshay.product.dtos.product.ProductResponseDTO;
import com.akshay.product.dtos.product.ProductUpdateRequestDTO;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.exceptions.ProductExceptions;
import com.akshay.product.repositories.projections.ProductProjection;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    public ProductResponseDTO getAProduct(Long id) throws ProductExceptions;
    public Page<ProductResponseDTO> getAllProducts(int pageNumber, int pageSize, String fieldName, String sortDir);
    public ProductResponseDTO createAProduct(String title, BigDecimal price, String imageUrl, String category, String description) throws CategoryExcaptions, ProductExceptions;
    public void deleteAProduct(Long id) throws ProductExceptions;
    public ProductResponseDTO updateAProduct(Long id, ProductUpdateRequestDTO product) throws ProductExceptions, CategoryExcaptions;
    public List<ProductResponseDTO> getProductsByCategoryId(Long categoryId) throws CategoryExcaptions, ProductExceptions;
    public List<ProductProjection> getProductsByCategoryIdUsingProjections(Long categoryId) throws CategoryExcaptions, ProductExceptions;

    public ProductResponseDTO createAProduct(ProductCreateRequestDTO request) throws CategoryExcaptions, ProductExceptions;
}
