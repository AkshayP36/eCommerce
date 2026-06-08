package com.akshay.product.dtos.product;

import com.akshay.product.model.product.Product;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FakeStoreProductDTO {
    private Long id;
    private String title;
    private BigDecimal price;
    private String description;
    private String category;
    private String image;

    public Product getProduct(){
        Product product = new Product();
        product.setTitle(title);
        product.setPrice(price);
        product.setDescription(description);
        product.setImageUrl(image);
        product.setCreatedAt(Instant.now());
        product.setUpdatedAt(Instant.now());
//        Category category1 = new Category(id, category);
//        product.setCategory(category1);
        return product;
    }
}


//{
//        "id": 0,
//        "title": "string",
//        "price": 0.1,
//        "description": "string",
//        "category": "string",
//        "image": "http://example.com"
//        }