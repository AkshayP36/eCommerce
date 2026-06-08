package com.akshay.product.dtos.category;

import com.akshay.product.model.category.Category;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class CategoryDTO {
    private Long id;
    private String name;
    private String image;

    public Category getCategory(){
        Category category = new Category();
        category.setId(id);
        category.setTitle(name);
        category.setCreatedAt(Instant.now());
        category.setUpdatedAt(Instant.now());
        return category;
    }
}
