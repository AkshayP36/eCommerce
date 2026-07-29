package com.akshay.product.repositories.category;

import com.akshay.product.model.category.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    //Get
    Optional<Category> findByTitle(String catagoryTitle);
    // Get all

    //Update

    //Delete

    //Create


}
