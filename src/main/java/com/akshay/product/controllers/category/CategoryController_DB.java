package com.akshay.product.controllers.category;

import com.akshay.product.dtos.errors.ErrorDTO;
import com.akshay.product.exceptions.CategoryExcaptions;
import com.akshay.product.model.category.Category;
import com.akshay.product.services.category.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("v1/ecommerce/category")
public class CategoryController_DB {

    @Autowired
    @Qualifier("categoryServiceDB")
    private CategoryService categoryService;

    @GetMapping("/{id}")
    public ResponseEntity<Category> getACategory(@PathVariable("id") Long id) throws CategoryExcaptions{
        Category category = categoryService.getACategory(id);
        if(category==null){
            throw new CategoryExcaptions("Category with Id not found = "+id);
        }
        ResponseEntity<Category> response = new ResponseEntity<>(category, HttpStatus.OK);
        return response;
    }
    @GetMapping("/title/{catagoryTitle}")
    public ResponseEntity<Category> getACategory(@PathVariable("catagoryTitle") String catagoryTitle) throws CategoryExcaptions{
        Category category = categoryService.getACategory(catagoryTitle);
        if(category==null){
            throw new CategoryExcaptions("No Product Catagory found with title - "+ catagoryTitle);
        }
        ResponseEntity<Category> response = new ResponseEntity<>(category, HttpStatus.OK);
        return response;
    }

    @GetMapping("/")
    public ResponseEntity<List<Category>> getAllCatagories() throws CategoryExcaptions{
        List<Category> categoryList = categoryService.getAllCatagories();
        if(categoryList==null || categoryList.size()==0){
            throw new CategoryExcaptions("No Category available now");
        }
        ResponseEntity<List<Category>> response = new ResponseEntity<>(categoryList, HttpStatus.OK);
        return response;
    }

    @PostMapping("/")
    public ResponseEntity<Category> createACategory(@RequestBody Category category) throws CategoryExcaptions {
        Category newCategory = categoryService.createACategory(category.getTitle());

        ResponseEntity<Category> response = new ResponseEntity<>(newCategory, HttpStatus.OK);
        return response;
    }
    @DeleteMapping("/{id}")
    public boolean deleteACategory(@PathVariable("id") Long id) throws CategoryExcaptions{
        boolean isDeleted = categoryService.deleteACategory(id);
        return true;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable("id")Long id, @RequestBody Category updatedCategory) throws CategoryExcaptions {
        Category existingCategory = getACategory(id).getBody();
        existingCategory.setTitle(updatedCategory.getTitle());
        existingCategory.setUpdatedAt(Instant.now());

        Category newUpdatedCategory = categoryService.updateACategory(existingCategory);
        ResponseEntity<Category> response = new ResponseEntity<>(newUpdatedCategory, HttpStatus.OK);
        return response;
    }

    @ExceptionHandler(CategoryExcaptions.class)
    public ResponseEntity<ErrorDTO> categoryExceptionHandler(Exception e){
        ErrorDTO errorDTO = new ErrorDTO();
        errorDTO.setMessage(e.getMessage());
        ResponseEntity<ErrorDTO> response = new ResponseEntity<>(errorDTO, HttpStatus.NOT_FOUND);
        return response;
    }
}
