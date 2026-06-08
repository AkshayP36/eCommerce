package com.akshay.product.controllers.category;

import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.model.category.Category;
import com.akshay.product.services.category.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/platzi/category")
public class CategoryController_PlatziFakeStore {

    @Autowired
    @Qualifier("platziFakeStore")
    private CategoryService categoryService;

    @GetMapping("/{id}")
    public Category getACatagory(@PathVariable("id") Long id) throws CategoryExcaptions {
        return categoryService.getACategory(id);
    }
}
