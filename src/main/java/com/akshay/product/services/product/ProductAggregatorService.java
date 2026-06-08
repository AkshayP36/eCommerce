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

public class ProductAggregatorService implements ProductService{
    @Override
    public ProductResponseDTO getAProduct(Long id) throws ProductExceptions {
        return null;
    }

    @Override
    public Page<ProductResponseDTO> getAllProducts(int pageNumber, int pageSize, String fieldName, String sortDir) {
        return null;
    }

    @Override
    public ProductResponseDTO createAProduct(String title, BigDecimal price, String imageUrl, String category, String description) throws CategoryExcaptions, ProductExceptions {
        return null;
    }

    @Override
    public void deleteAProduct(Long id) {

    }

    @Override
    public ProductResponseDTO updateAProduct(Long id, ProductUpdateRequestDTO product) {
        return null;
    }

    @Override
    public List<ProductResponseDTO> getProductsByCategoryId(Long categoryId) throws CategoryExcaptions, ProductExceptions {
        return List.of();
    }

    @Override
    public List<ProductProjection> getProductsByCategoryIdUsingProjections(Long categoryId) throws CategoryExcaptions, ProductExceptions {
        return List.of();
    }

    @Override
    public ProductResponseDTO createAProduct(ProductCreateRequestDTO request) throws CategoryExcaptions {
        return null;
    }
}
