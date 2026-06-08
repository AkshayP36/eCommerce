package com.akshay.product.services.category;

import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.model.category.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service("platziFakeStore")
public class PlatziFakeStoreAPI_CategoryService implements CategoryService {

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public Category getACategory(Long id) throws CategoryExcaptions {
        String url = "https://api.escuelajs.co/api/v1/categories"+id;
        Category category = restTemplate.getForObject(url, Category.class);
        if(category==null) {
            throw new CategoryExcaptions("Category not found");
        }
        return category;
    }

    @Override
    public Category getACategory(String catagoryTitle) throws CategoryExcaptions {
        return null;
    }

    @Override
    public List<Category> getAllCatagories() throws CategoryExcaptions {
        return List.of();
    }

    @Override
    public Category createACategory(String title) throws CategoryExcaptions {
        return null;
    }

    @Override
    public Category updateACategory(Category category) {
        return null;
    }

    @Override
    public boolean deleteACategory(Long id) throws CategoryExcaptions {
        return false;
    }
}
