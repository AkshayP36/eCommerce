package com.akshay.product.services.category;

import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.model.category.Category;

import java.util.List;

public interface CategoryService {
    public Category getACategory(Long id) throws CategoryExcaptions;
    public Category getACategory(String catagoryTitle) throws CategoryExcaptions;
    public List<Category> getAllCatagories() throws CategoryExcaptions;
    public Category createACategory(String title) throws CategoryExcaptions;
    public Category updateACategory(Category category);
    public boolean deleteACategory(Long id) throws CategoryExcaptions;
}
