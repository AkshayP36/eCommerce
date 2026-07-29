package com.akshay.product.repositories.products;

import com.akshay.product.model.product.Product;
import com.akshay.product.repositories.projections.ProductProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    //Learning - Repository works with Entity and not DTO. hence we are passing Product for JpaRepository, not ProductResponse

    //Get
    Optional<Product> findByTitle(String title);
    List<Product> findByDescription(String description);

    //Get All
    //Solving N+1 problem
    // This tells Hibernate:
    // "While fetching products, fetch category also in same query"
    @EntityGraph(attributePaths = {"category"})
    Page<Product> findAll(Pageable pagable);

    //Save

    //Update

    //Delete

    //Joint Queries

    // Implement NativeQuery
    @Query(value = "select * from product p where p.category_id =:categoryId", nativeQuery = true)
    List<Product> getProductByCategoryIdNativeQueries(@Param("categoryId") Long categoryId);

    //Implementing projections
    @Query("select p.title as title, p.description as description from Product p where p.category.id =:categoryId")
    List<ProductProjection> getProductByCategoryIdProjections(@Param("categoryId") Long categoryId);

}
