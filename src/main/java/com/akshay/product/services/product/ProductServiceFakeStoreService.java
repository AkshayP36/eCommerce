package com.akshay.product.services.product;

import com.akshay.product.dtos.product.FakeStoreProductDTO;
import com.akshay.product.dtos.product.ProductCreateRequestDTO;
import com.akshay.product.dtos.product.ProductResponseDTO;
import com.akshay.product.dtos.product.ProductUpdateRequestDTO;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.exceptions.ProductExceptions;
import com.akshay.product.model.product.Product;
import com.akshay.product.repositories.projections.ProductProjection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service("productServiceViaFakeStore")
public class ProductServiceFakeStoreService implements ProductService{

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public ProductResponseDTO getAProduct(Long id) throws ProductExceptions {
        String url = "https://fakestoreapi.com/products/"+id;
        FakeStoreProductDTO fakeStoreProductDTO = restTemplate.getForObject(url, FakeStoreProductDTO.class);
        if(fakeStoreProductDTO == null)
            throw new ProductExceptions("Product not found with id "+ id);
        return null;
    }

    @Override
    public Page<ProductResponseDTO> getAllProducts(int pageNumber, int pageSize, String fieldName, String sortDir) {
        return null;
    }


    public List<Product> getAllProducts() {
        String url = "https://fakestoreapi.com/products";
        FakeStoreProductDTO[] fakeStoreProductDTOList = restTemplate.getForObject(url,FakeStoreProductDTO[].class);

        //convert array to list
        List<Product> productList = new ArrayList<>();
        for(FakeStoreProductDTO fakeStoreProductDTO: fakeStoreProductDTOList){
            Product product = new Product();
            product.setId(fakeStoreProductDTO.getId());
            product.setTitle(fakeStoreProductDTO.getTitle());
            product.setPrice(fakeStoreProductDTO.getPrice());
            product.setDescription(fakeStoreProductDTO.getDescription());
            product.setImageUrl(fakeStoreProductDTO.getImage());
//            Category category = new Category(fakeStoreProductDTO.getId(), fakeStoreProductDTO.getCategory());
//            product.setCategory(category);
            product.setCreatedAt(Instant.now());
            product.setUpdatedAt(Instant.now());
            productList.add(product);
        }
        return productList;
    }

    @Override
    public ProductResponseDTO createAProduct(String title, BigDecimal price, String imageUrl, String category,
                                             String description) {
        FakeStoreProductDTO fakeStoreProductDTO = new FakeStoreProductDTO();
        fakeStoreProductDTO.setTitle(title);
        fakeStoreProductDTO.setPrice(price);
        fakeStoreProductDTO.setImage(imageUrl);
        fakeStoreProductDTO.setDescription(description);
        fakeStoreProductDTO.setCategory(category);

        String url = "https://fakestoreapi.com/products";
//        ProductResponse product = restTemplate.postForObject(url, fakeStoreProductDTO, FakeStoreProductDTO.class).getProduct();
        return null;
    }

    @Override
    public void deleteAProduct(Long id) {
        String url = "https://fakestoreapi.com/products/"+id;
        restTemplate.delete(url);
    }

    @Override
    public ProductResponseDTO updateAProduct(Long id, ProductUpdateRequestDTO request) {
        //check if product exists first before updating
//        Product product = getAProduct(id);


//        Product upadtedProduct = new

        return new ProductResponseDTO();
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
